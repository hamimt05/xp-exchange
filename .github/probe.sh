CP=$(gradle -q -I .github/cp.gradle printCp --no-daemon | sed -n 's/^CP //p' | paste -sd:)
for j in $(echo "$CP" | tr : ' '); do case $j in *.jar) unzip -Z1 "$j" 2>/dev/null;; esac; done | grep '\.class$' | sed 's/\.class$//;s#/#.#g' | sort -u > /tmp/all
for n in AddReloadListenerEvent SimpleJsonResourceReloadListener FileToIdConverter PlayerInteractEvent PlayerInteractEvent\$EntityInteract PlayerInteractEvent\$EntityInteractSpecific \
         VillagerData Villager InteractionResult Inventory ExtraCodecs BuiltInRegistries ServerPlayer CancellableEventBus RegisterCommandsEvent; do
  for c in $(grep -E "^net\.minecraft.*\.${n/\$/\\\$}$" /tmp/all); do
    echo "=== $c"
    javap -cp "$CP" -constants "$c" | grep -vE 'lambda|static final net.minecraft.(network.syncher|world.entity.ai.memory)' > /tmp/o
    case $c in
      *Villager) grep -E 'class|getVillagerData|VillagerData|isBaby|isTrading|isSleeping|isAlive' /tmp/o ;;
      *ServerPlayer) grep -E 'class|giveExperiencePoints|sendSystemMessage|sendOverlayMessage|displayClientMessage|level\(\)|isSpectator' /tmp/o ;;
      *BuiltInRegistries) grep -E ' ITEM;' /tmp/o ;;
      *ExtraCodecs) grep -E 'POSITIVE_INT|NON_NEGATIVE|intRange' /tmp/o ;;
      *) cat /tmp/o ;;
    esac
  done
done
echo "=== Player"; javap -cp "$CP" net.minecraft.world.entity.player.Player | grep -E 'giveExperience|sendSystemMessage|sendOverlayMessage|displayClientMessage|getInventory|containerMenu|isSpectator'
echo "=== LivingEntity"; javap -cp "$CP" net.minecraft.world.entity.LivingEntity | grep -E 'sendSystemMessage|isSleeping|isBaby'
echo "=== ItemStack"; javap -cp "$CP" net.minecraft.world.item.ItemStack | grep -E ' is\(|getItem\(\)|getCount|shrink|isEmpty|getComponentsPatch|isComponentsPatchEmpty|typeHolder'
