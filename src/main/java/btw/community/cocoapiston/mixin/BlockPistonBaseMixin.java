package btw.community.cocoapiston.mixin;

import btw.community.cocoapiston.CocoaPistonState;
import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockPistonBase.class)
public abstract class BlockPistonBaseMixin extends Block {
    @Shadow protected boolean isSticky;

    protected BlockPistonBaseMixin(int par1, Material par2Material) {
        super(par1, par2Material);
    }

    // === PUSH ===
    @Inject(method = "tryExtend", at = @At("HEAD"))
    private void beforePush(World world, int x, int y, int z, int facingTo, CallbackInfoReturnable<Boolean> cir) {
        CocoaPistonState.isPistonPulling = true;
    }

    @Inject(method = "tryExtend", at = @At("RETURN"))
    private void afterPush(World world, int x, int y, int z, int facingTo, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && !world.isRemote) {
            // Only scan at the log's ORIGINAL position (one block in front of piston).
            // Do NOT scan further or we'll chain-move beans infinitely.
            int cx = x + Facing.offsetsXForSide[facingTo];
            int cy = y + Facing.offsetsYForSide[facingTo];
            int cz = z + Facing.offsetsZForSide[facingTo];

            for (int face = 0; face < 6; face++) {
                if (face == facingTo || face == Facing.oppositeSide[facingTo]) continue;

                int bx = cx + Facing.offsetsXForSide[face];
                int by = cy + Facing.offsetsYForSide[face];
                int bz = cz + Facing.offsetsZForSide[face];

                int id = world.getBlockId(bx, by, bz);
                if (id != Block.cocoaPlant.blockID) continue;

                Block block = Block.blocksList[id];
                if (!block.isBlockAttachedToFacing(world, bx, by, bz, Facing.oppositeSide[face])) continue;

                int tx = bx + Facing.offsetsXForSide[facingTo];
                int ty = by + Facing.offsetsYForSide[facingTo];
                int tz = bz + Facing.offsetsZForSide[facingTo];

                if (world.isAirBlock(tx, ty, tz)) {
                    int meta = world.getBlockMetadata(bx, by, bz);
                    world.setBlock(bx, by, bz, 0, 0, 3);
                    world.setBlock(tx, ty, tz, Block.cocoaPlant.blockID, meta, 3);
                }
            }
        }
        CocoaPistonState.isPistonPulling = false;
    }

    // === PULL ===
    @Inject(method = "onBlockEventReceived", at = @At("HEAD"))
    private void beforeRetract(World world, int x, int y, int z, int eventID, int orientation, CallbackInfoReturnable<Boolean> cir) {
        if (eventID == 1 && this.isSticky) {
            CocoaPistonState.isPistonPulling = true;
        }
    }

    @Inject(method = "onBlockEventReceived", at = @At("RETURN"))
    private void afterRetract(World world, int x, int y, int z, int eventID, int orientation, CallbackInfoReturnable<Boolean> cir) {
        if (eventID == 1 && this.isSticky) {
            if (cir.getReturnValue()) {
                // x,y,z are MODIFIED (shifted +orientation) by the time RETURN fires
                int logOldX = x + Facing.offsetsXForSide[orientation];
                int logOldY = y + Facing.offsetsYForSide[orientation];
                int logOldZ = z + Facing.offsetsZForSide[orientation];
                int pullDir = Facing.oppositeSide[orientation];
                relocateBeansFrom(world, logOldX, logOldY, logOldZ, pullDir);
            }
            CocoaPistonState.isPistonPulling = false;
        }
    }

    @Unique
    private void relocateBeansFrom(World world, int oldX, int oldY, int oldZ, int moveDir) {
        if (world.isRemote) return;
        for (int face = 0; face < 6; face++) {
            int bx = oldX + Facing.offsetsXForSide[face];
            int by = oldY + Facing.offsetsYForSide[face];
            int bz = oldZ + Facing.offsetsZForSide[face];
            int id = world.getBlockId(bx, by, bz);
            if (id != Block.cocoaPlant.blockID) continue;
            Block block = Block.blocksList[id];
            if (!block.isBlockAttachedToFacing(world, bx, by, bz, Facing.oppositeSide[face])) continue;
            int tx = bx + Facing.offsetsXForSide[moveDir];
            int ty = by + Facing.offsetsYForSide[moveDir];
            int tz = bz + Facing.offsetsZForSide[moveDir];
            if (world.isAirBlock(tx, ty, tz)) {
                int meta = world.getBlockMetadata(bx, by, bz);
                world.setBlock(bx, by, bz, 0, 0, 3);
                world.setBlock(tx, ty, tz, Block.cocoaPlant.blockID, meta, 3);
            }
        }
    }
}
