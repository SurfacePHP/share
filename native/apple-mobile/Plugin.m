#import "SurfaceApplePlugin.h"

SURFACE_APPLE_PLUGIN(share, ^(NSString *op, NSDictionary *args, SurfaceCompletion done) {
#if TARGET_OS_IOS
    if (![op isEqualToString:@"text"] || ![args[@"text"] isKindOfClass:NSString.class]) {
        done(nil, @"Invalid share operation");
        return;
    }
    UIViewController *presenter = surface_apple_presenter();
    if (!presenter) { done(nil, @"No available foreground presenter"); return; }
    UIActivityViewController *activity = [[UIActivityViewController alloc] initWithActivityItems:@[args[@"text"]] applicationActivities:nil];
    activity.popoverPresentationController.sourceView = presenter.view;
    activity.popoverPresentationController.sourceRect = CGRectMake(CGRectGetMidX(presenter.view.bounds), CGRectGetMidY(presenter.view.bounds), 1, 1);
    [presenter presentViewController:activity animated:YES completion:^{ done(@YES, nil); }];
#else
    done(nil, @"Text sharing is unavailable on tvOS");
#endif
})
