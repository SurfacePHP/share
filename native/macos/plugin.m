#import <AppKit/AppKit.h>
#define PLUGIN_ID "share"
#include "abi.h"
#include "requests.h"

static NSSharingServicePicker *activePicker;

@interface SurfaceShareDelegate : NSObject <NSSharingServicePickerDelegate>
@end

@implementation SurfaceShareDelegate
- (void)sharingServicePicker:(NSSharingServicePicker *)picker
       didChooseSharingService:(NSSharingService *)service {
    if (activePicker == picker) activePicker = nil;
}
@end

static NSDictionary *dispatch(NSString *operation, NSDictionary *payload) {
    if (!NSThread.isMainThread) return failure(@"Sharing requires the app main thread.");
    if ([operation isEqualToString:@"poll"]) return poll_request(payload);
    if (![operation isEqualToString:@"text"]) return failure(@"Unknown share operation.");
    NSString *value = text(payload, @"text");
    NSView *view = NSApp.keyWindow.contentView;
    if (!value || !view) return failure(@"Sharing requires text and an active window.");
    if (activePicker) return failure(@"A sharing picker is already open.");
    NSSharingServicePicker *picker = [[NSSharingServicePicker alloc] initWithItems:@[value]];
    static SurfaceShareDelegate *delegate;
    if (!delegate) delegate = [[SurfaceShareDelegate alloc] init];
    picker.delegate = delegate;
    NSString *token = begin_request();
    if (!token) return failure(@"Too many uncollected sharing requests.");
    activePicker = picker;
    // Menu tracking can enter a nested AppKit event loop. Present only after
    // the PHP call has returned to the host event loop.
    dispatch_async(dispatch_get_main_queue(), ^{
        @try {
            if (!view.window || view.window != NSApp.keyWindow) {
                activePicker = nil;
                finish_request(token, failure(@"Sharing window is no longer active."));
                return;
            }
            [picker showRelativeToRect:view.bounds ofView:view preferredEdge:NSMinYEdge];
            finish_request(token, success(@YES));
        } @catch (NSException *exception) {
            activePicker = nil;
            finish_request(token, failure(@"Cannot present sharing picker."));
        }
    });
    return success(@{@"request": token});
}
