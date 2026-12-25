package br.com.jaguat.webshooter;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.particle.ParticleTypes;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
public final class WebTetherManager {
 private record Tether(Vec3d anchor, boolean swing) {}
 private static final Map<UUID, Tether> TETHERS = new ConcurrentHashMap<>();
 private WebTetherManager() {}
 public static void attach(UUID playerId, Vec3d anchor, boolean swing) { TETHERS.put(playerId, new Tether(anchor, swing)); }
 public static void release(UUID playerId) { TETHERS.remove(playerId); }
 public static void tick(MinecraftServer server) {
  for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
   Tether tether = TETHERS.get(player.getUuid()); if (tether == null) continue;
   if (player.isRemoved() || player.isDead() || player.isSneaking()) { release(player.getUuid()); continue; }
   Vec3d anchor = tether.anchor(); Vec3d playerPoint = player.getPos().add(0, player.getHeight() * 0.55, 0); Vec3d delta = anchor.subtract(playerPoint); double distance = delta.length();
   if (distance < 2.0 || distance > 80.0) { release(player.getUuid()); continue; }
   Vec3d direction = delta.normalize(); Vec3d velocity = player.getVelocity();
   if (tether.swing()) { Vec3d horizontal = new Vec3d(direction.x, 0, direction.z); if (horizontal.lengthSquared() > 0.0001) velocity = velocity.add(horizontal.normalize().multiply(0.075)); velocity = velocity.add(direction.multiply(0.035)); }
   else velocity = velocity.add(direction.multiply(0.13));
   double maxSpeed = tether.swing() ? 1.25 : 1.65; if (velocity.length() > maxSpeed) velocity = velocity.normalize().multiply(maxSpeed);
   player.setVelocity(velocity); player.velocityModified = true; player.fallDistance = 0.0F;
   if (player.getWorld() instanceof ServerWorld world) { int points = Math.min(12, Math.max(2, (int) (distance / 2.5))); for (int i = 1; i < points; i++) { Vec3d p = playerPoint.lerp(anchor, (double) i / points); world.spawnParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0); } }
  }
 }
}
