package archipelagoon.randomizer;

import archipelagoon.ap.APContext;
import archipelagoon.ap.mapping.LocationState;
import archipelagoon.ap.mapping.locations.Shops;
import archipelagoon.data.APInventoryEntry;
import archipelagoon.data.APShopEntry;
import archipelagoon.data.SlotData;
import legend.game.inventory.InventoryEntry;
import legend.game.inventory.ItemStack;
import legend.game.inventory.screens.ShopScreen;
import legend.game.types.Shop;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static archipelagoon.ap.mapping.locations.Shops.EARLY_SHOP_LOCATIONS;
import static legend.lodmod.LodItems.ANGELS_PRAYER;
import static legend.lodmod.LodItems.BODY_PURIFIER;
import static legend.lodmod.LodItems.HEALING_POTION;
import static legend.lodmod.LodItems.MIND_PURIFIER;

public final class ShopManager {
  private static final ShopManager INSTANCE = new ShopManager();

  private ShopManager() {
  }

  public static ShopManager getInstance() {
    return INSTANCE;
  }

  private static int getItemPrice(final Random rand, final int min, final int max, final double weight) {
    final int basePrice = rand.nextInt(min, max + 1);

    final int price = (int)Math.round(basePrice - (basePrice - min) * weight);
    return Math.clamp(price, min, max);
  }

  public static int getEarlyItemPrice(final Random rand, final double weight) {
    final APContext ctx = APContext.getContext();
    final SlotData slotData = ctx.getSlotData();

    final int min = slotData.minimumShopPrice;
    final int max = slotData.minimumShopPrice + 30;

    return getItemPrice(rand, min, max, weight);
  }

  public static int getItemPrice(final Random rand) {
    final APContext ctx = APContext.getContext();
    final SlotData slotData = ctx.getSlotData();

    final int min = slotData.minimumShopPrice;
    final int max = slotData.maximumShopPrice;

    return getItemPrice(rand, min, max, 0);
  }

  public List<ShopScreen.ShopEntry<?>> getRepeatConsumables() {
    final APContext ctx = APContext.getContext();
    final SlotData slotData = ctx.getSlotData();
    if(slotData.allowRepeatConsumables == 0) {
      return List.of();
    }

    final List<ShopScreen.ShopEntry<?>> entries = new ArrayList<>();

    final InventoryEntry<?> angelsPrayer = new ItemStack(ANGELS_PRAYER.get());
    final InventoryEntry<?> healingPotion = new ItemStack(HEALING_POTION.get());
    final InventoryEntry<?> mindPurifier = new ItemStack(MIND_PURIFIER.get());
    final InventoryEntry<?> bodyPurifier = new ItemStack(BODY_PURIFIER.get());

    entries.add(new ShopScreen.ShopEntry<>(angelsPrayer, angelsPrayer.getBuyPrice()));
    entries.add(new ShopScreen.ShopEntry<>(healingPotion, healingPotion.getBuyPrice()));
    entries.add(new ShopScreen.ShopEntry<>(mindPurifier, mindPurifier.getBuyPrice()));
    entries.add(new ShopScreen.ShopEntry<>(bodyPurifier, bodyPurifier.getBuyPrice()));
    return entries;
  }

  public List<ShopScreen.ShopEntry<?>> getShopItems(final Shop shop) {
    final APContext ctx = APContext.getContext();
    final SlotData slotData = ctx.getSlotData();

    final int numberOfSlots = slotData.getShopSlots(shop.getRegistryId());
    final List<Long> shopSlots = Shops.getShopLocationIds(shop.getRegistryId()).stream().limit(numberOfSlots).toList();
    final List<LocationState> slots = ctx.getLocationStates().stream()
      .filter(ls -> shopSlots.contains(ls.getLocationID())).toList();

    final List<ShopScreen.ShopEntry<?>> entries = new ArrayList<>();

    final int shopSeed = Shops.getShopIndex(shop.getRegistryId());
    final Random rand = new Random(slotData.slotSeed + shopSeed);
    final double weight = rand.nextDouble();

    for(final LocationState locationState : slots) {
      final int price;

      if(EARLY_SHOP_LOCATIONS.contains(shop.getRegistryId())) {
        price = getEarlyItemPrice(rand, weight);
      } else {
        price = getItemPrice(rand);
      }

      final APInventoryEntry entry = new APInventoryEntry(locationState);
      entries.add(new APShopEntry(entry, price));
    }

    return entries;
  }
}
