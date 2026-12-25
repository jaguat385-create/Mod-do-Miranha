package br.com.jaguat.webshooter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.entity.projectile.ProjectileUtil;
public class WebToolItem extends Item {
 public enum Mode { ZIP, SWING, TRAP, QUICK_TRAP, IMPACT }
 private final Mode mode;
 public WebToolItem(Settings settings, Mode mode) { super(settings); this.mode = mode; }
 @Override public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
  ItemStack stack = user.getStackInHand(hand);
  if (user.isSneaking()) { if (!world.isClient) WebTetherManager.release(user.getUuid()); return TypedActionResult.success(stack, world.isClient); }
  if (world.isClient) return TypedActionResult.success(stack, true);
  Vec3d start = user.getCameraPosVec(1.0F);
  Vec3d end = start.add(user.getRotationVec(1.0F).multiply(40.0));
  EntityHitResult entityHit = ProjectileUtil.getEntityCollision(world, user, start, end, user.getBoundingBox().stretch(end.subtract(start)).expand(1.0), entity -> entity instanceof LivingEntity && entity.isAlive() && entity != user);
  if (mode == Mode.TRAP || mode == Mode.QUICK_TRAP || mode == Mode.IMPACT) {
   if (entityHit != null && entityHit.getEntity() instanceof LivingEntity target) {
    if (mode == Mode.IMPACT) { target.damage(world.getDamageSources().playerAttack(user), 7.0F); target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 30, 1)); }
    else { int duration = mode == Mode.QUICK_TRAP ? 50 : 100; target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, duration, 6)); target.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, duration, 128)); }
    user.getItemCooldownManager().set(this, mode == Mode.QUICK_TRAP ? 3 : 10);
   } else {
    BlockHitResult blockHit = world.raycast(new RaycastContext(start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, user));
    if (blockHit.getType() == HitResult.Type.BLOCK && (mode == Mode.TRAP || mode == Mode.QUICK_TRAP)) WebTetherManager.attach(user.getUuid(), Vec3d.ofCenter(blockHit.getBlockPos()), false);
   }
  } else {
   BlockHitResult hit = world.raycast(new RaycastContext(start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, user));
   if (hit.getType() == HitResult.Type.BLOCK) WebTetherManager.attach(user.getUuid(), Vec3d.ofCenter(hit.getBlockPos()), mode == Mode.SWING);
  }
  return TypedActionResult.success(stack, false);
 }
}
