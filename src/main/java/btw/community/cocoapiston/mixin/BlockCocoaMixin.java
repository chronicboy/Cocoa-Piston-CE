package btw.community.cocoapiston.mixin;

import btw.community.cocoapiston.CocoaPistonState;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockCocoa.class)
public abstract class BlockCocoaMixin extends BlockDirectional {
    protected BlockCocoaMixin(int par1, Material par2Material) {
        super(par1, par2Material);
    }

    @Override
    public int getMobilityFlag() {
        return 0;
    }

    @Override
    public boolean canBlockBePulledByPiston(World world, int x, int y, int z, int direction) {
        return false;
    }

    @Override
    public boolean isBlockAttachedToFacing(IBlockAccess blockAccess, int i, int j, int k, int iFacing) {
        int iMetadata = blockAccess.getBlockMetadata(i, j, k);
        int iDirection = getDirection(iMetadata);
        if (iDirection == 0 && iFacing == 3) return true;
        if (iDirection == 1 && iFacing == 4) return true;
        if (iDirection == 2 && iFacing == 2) return true;
        if (iDirection == 3 && iFacing == 5) return true;
        return false;
    }

    /**
     * Suppress cocoa bean breaking during piston operations.
     * Without this, beans drop when their log support temporarily becomes air.
     */
    @Inject(method = "onNeighborBlockChange", at = @At("HEAD"), cancellable = true)
    private void suppressBreakDuringPistonMove(World world, int x, int y, int z, int neighborBlockId, CallbackInfo ci) {
        if (CocoaPistonState.isPistonPulling) {
            ci.cancel();
        }
    }

    /**
     * Allow cocoa beans to stay when their support is a pistonMoving block
     * containing a jungle log, or during active piston operations.
     */
    @Inject(method = "canBlockStay", at = @At("HEAD"), cancellable = true)
    private void allowStayDuringPistonMove(World world, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (CocoaPistonState.isPistonPulling) {
            cir.setReturnValue(true);
            return;
        }
        // Also allow if support position has a pistonMoving block storing a jungle log
        int iMetadata = world.getBlockMetadata(x, y, z);
        int iDirection = getDirection(iMetadata);
        int iLogX = x + Direction.offsetX[iDirection];
        int iLogZ = z + Direction.offsetZ[iDirection];
        int iBlockID = world.getBlockId(iLogX, y, iLogZ);
        if (iBlockID == Block.pistonMoving.blockID) {
            TileEntity tileEntity = world.getBlockTileEntity(iLogX, y, iLogZ);
            if (tileEntity instanceof TileEntityPiston) {
                TileEntityPiston pte = (TileEntityPiston) tileEntity;
                if (pte.getStoredBlockID() == Block.wood.blockID &&
                        (pte.getBlockMetadata() & 3) == 3) {
                    cir.setReturnValue(true);
                }
            }
        }
    }
}
