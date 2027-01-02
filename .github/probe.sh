CP=$(gradle -q -I .github/cp.gradle printCp --no-daemon | sed -n 's/^CP //p' | paste -sd:)
for j in $(echo "$CP" | tr : ' '); do case $j in *.jar) unzip -Z1 "$j" 2>/dev/null;; esac; done | grep '\.class$' | sed 's/\.class$//;s#/#.#g' | sort -u > /tmp/all
M=net.minecraft.client.gui.screens.MenuScreens
echo "=== key"; javap -cp "$CP" -p -c $M | grep -A12 -E '(menuTypeKey|getConstructor)\(net.minecraft.world.inventory.MenuType' | head -50
echo "=== refs"; for c in $(grep -E '^net\.(minecraft\.client|minecraft\.core|minecraftforge)\.' /tmp/all); do echo $c; done > /tmp/cand
for c in net.minecraft.client.Minecraft net.minecraft.core.registries.BuiltInRegistries net.minecraft.core.registries.Registries $(grep -E '^net\.minecraft\.client\..*(Registr|Bootstrap)[A-Za-z]*$' /tmp/all); do
  javap -cp "$CP" -p -c $c 2>/dev/null | grep -E 'MenuScreens|ScreenConstructor' | head -5 | sed "s|^|$c: |"; javap -cp "$CP" -p $c 2>/dev/null | grep -E 'ScreenConstructor|MENU_SCREEN' | sed "s|^|$c: |"; done
echo "=== forgepatch"; for c in $(grep -E '^net\.minecraftforge\.(client|registries|fml)\.' /tmp/all); do javap -cp "$CP" -p $c 2>/dev/null | grep -E 'MenuScreens|ScreenConstructor' | sed "s|^|$c: |"; done | head -20
