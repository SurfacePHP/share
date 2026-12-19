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
    return submit(operation, payload, ^(NSString *token) {
        if (![operation isEqual:@"text"]) { finish_request(token, failure(@"Unknown share operation.")); return; }
        NSString *value = text(payload, @"text");
        NSView *view = NSApp.keyWindow.contentView;
        if (!value || !view) { finish_request(token, failure(@"Sharing requires text and an active window.")); return; }
        if (activePicker) { finish_request(token, failure(@"A sharing picker is already open.")); return; }
        NSSharingServicePicker *picker = [[NSSharingServicePicker alloc] initWithItems:@[value]];
        static SurfaceShareDelegate *delegate;
        if (!delegate) delegate = [[SurfaceShareDelegate alloc] init];
        picker.delegate = delegate;
        activePicker = picker;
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
}
