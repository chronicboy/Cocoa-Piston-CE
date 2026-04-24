package btw.community.cocoapiston;

/**
 * Shared state for the Cocoa Piston mod.
 * Used to communicate between the BlockPistonBase and BlockCocoa mixins.
 */
public class CocoaPistonState {
    /**
     * When true, cocoa beans will NOT break when their support log disappears.
     * This is set to true during a sticky piston retraction and cleared afterwards.
     */
    public static boolean isPistonPulling = false;
}
