package br.com.jaguat.webshooter;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
public class JaguatWebShooter implements ModInitializer {
 public static final String MOD_ID = "jaguat_web_shooter";
 public static final Item WEB_ZIP = register("web_zip", new WebToolItem(new Item.Settings().maxCount(1), WebToolItem.Mode.ZIP));
 public static final Item WEB_SWING = register("web_swing", new WebToolItem(new Item.Settings().maxCount(1), WebToolItem.Mode.SWING));
 public static final Item WEB_SHOT = register("web_shot", new WebToolItem(new Item.Settings().maxCount(1), WebToolItem.Mode.TRAP));
 public static final Item QUICK_WEB = register("quick_web", new WebToolItem(new Item.Settings().maxCount(1), WebToolItem.Mode.QUICK_TRAP));
 public static final Item WEB_IMPACT = register("web_impact", new WebToolItem(new Item.Settings().maxCount(1), WebToolItem.Mode.IMPACT));
 private static Item register(String name, Item item) { return Registry.register(Registries.ITEM, new Identifier(MOD_ID, name), item); }
 @Override public void onInitialize() {
  ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> { entries.add(WEB_ZIP); entries.add(WEB_SWING); entries.add(WEB_SHOT); entries.add(QUICK_WEB); entries.add(WEB_IMPACT); });
  ServerTickEvents.END_SERVER_TICK.register(WebTetherManager::tick);
 }
}
