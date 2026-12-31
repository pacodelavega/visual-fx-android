# Android screen patterns

## Expressive hierarchy

Start with the app’s [Material 3 theme](https://developer.android.com/develop/ui/compose/designsystems/material3). Keep the existing color scheme, typography and shape tokens when adapting a screen. Use tonal surfaces to group related content, an emphasized type role for the primary reading and a single high-emphasis action in the current task.

Use the project’s Expressive components when available. Choose a connected button group for related choices, a split button for a primary action with alternatives, or a floating toolbar for contextual tools. Avoid repeating a command in the app bar, toolbar and floating button. On older versions, use a segmented control, a button with an adjacent menu or a standard contextual app bar.

When the resolved version exposes [MotionScheme](https://developer.android.com/reference/kotlin/androidx/compose/material3/MotionScheme), use spatial specs for shape, size and position, and effects specs for color and opacity. Limit expressive motion to meaningful transitions. Keep touch bounds stable and support reduced motion. Check the first, peak and last frames.

## Navigation and panes

| Situation | Layout | Behavior to preserve |
| --- | --- | --- |
| Peer destinations | Navigation bar in compact windows, rail or drawer when space allows | Use the same destination IDs and back stacks as the window changes. |
| Collection and selection | One pane in compact windows, list and detail together when both fit | Preserve the selected ID. Back from compact detail returns to the previous list position. |
| Editor and preview | One primary pane, optional supporting pane | Preserve unsaved input, caret position and focus when the keyboard or hinge changes available space. |
| Settings | Group related rows, constrain line length, move summary alongside options when space allows | Make the whole toggle row one switch. Keep values in the existing preference owner. |

Use [NavigationSuiteScaffold](https://developer.android.com/develop/ui/compose/layouts/adaptive/build-adaptive-navigation) or the host’s existing adaptive navigation. For a [list-detail layout](https://developer.android.com/develop/adaptive-apps/guides/list-detail), use the available adaptive scaffold and navigator when supported. Let a single owner handle pane and destination Back events. Check deep links into detail, including a removed item.

Choose layouts from the current window size class and space left after navigation. Respect folding features and avoid placing controls across the hinge. Keep an existing page usable in a narrow freeform window. Apply scaffold padding and consume insets at one level. Check gesture navigation, three-button navigation, display cutouts and the IME.

## Controls and state

- Use a switch for an immediate binary setting. Use radio buttons for one of several mutually exclusive values. For an independent secondary action, provide a separate accessible target outside the first target.
- Keep form labels visible after typing. Associate errors with fields and offer a way to correct them. Move to the first invalid field on submission. Avoid submitting twice on rapid taps.
- Use stable keys for lazy content. Keep controls reachable when text wraps. Show a recovery action for an actionable error. Keep destructive changes reversible where possible.
- Follow [Compose accessibility defaults](https://developer.android.com/develop/ui/compose/accessibility/api-defaults). Give decorative icons a null description. Test that a screen reader announces each label, role and state once.

## Adaptive settings example

[AdaptiveSettings.kt](AdaptiveSettings.kt) uses stable Material 3 components and inherits the host theme. It accepts a plain list of toggles and a layout decision. Use the same option IDs in both layouts. Omit an unavailable action from the supplied list. Handle loading and empty states in the route.

Try a compact window with a long label and 200% font scale. Toggle the second row, widen the window, then restore the activity. The same setting should remain selected, the summary should move into its own column when space permits, and the switch should remain reachable without horizontal scrolling.
