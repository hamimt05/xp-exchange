CP=$(gradle -q -I .github/cp.gradle printCp --no-daemon | sed -n 's/^CP //p' | paste -sd:)
for j in $(echo "$CP" | tr : ' '); do case $j in *.jar) unzip -Z1 "$j" 2>/dev/null;; esac; done | grep '\.class$' | sed 's/\.class$//;s#/#.#g' | sort -u > /tmp/all
S=net.minecraft.client.gui.screens
echo "=== Screen"; javap -cp "$CP" -protected $S.Screen | grep -E 'extract|mouse|Renderable|addRenderableWidget|font;|width;|height;|minecraft;|rebuild|repositionElements'
echo "=== MouseScroll"; javap -cp "$CP" net.minecraft.client.gui.components.events.ContainerEventHandler net.minecraft.client.gui.components.events.GuiEventListener | grep -E 'mouseScrolled|mouseClicked'
echo "=== Renderable"; javap -cp "$CP" net.minecraft.client.gui.components.Renderable
echo "=== MenuScreens"; javap -cp "$CP" -p $S.MenuScreens | grep -v lambda
javap -cp "$CP" -p -c $S.MenuScreens | grep -A14 'static void bootstrap' | head -30
echo "=== keys"; javap -cp "$CP" net.minecraft.core.registries.Registries net.minecraft.core.registries.BuiltInRegistries net.minecraftforge.registries.ForgeRegistries 'net.minecraftforge.registries.ForgeRegistries$Keys' | grep -i -E 'screen|MENU'
echo "=== forge"; grep -E '^net\.minecraftforge\..*(Screen|Menu)[A-Za-z]*(\$[A-Za-z]+)?$' /tmp/all
echo "=== widget"; javap -cp "$CP" net.minecraft.client.gui.components.AbstractWidget | grep -E 'setMessage|setTooltip|isHovered|active;|visible;|getMessage'
javap -cp "$CP" net.minecraft.client.gui.components.Tooltip | grep create
echo "=== gfx"; javap -cp "$CP" net.minecraft.client.gui.GuiGraphicsExtractor | grep -E 'tooltip|Tooltip|int guiWidth|mouse'
echo "=== use"; javap -cp "$CP" -p -c net.minecraft.client.gui.screens.inventory.MerchantScreen | grep -E 'Method .*(setTooltipForNextFrame|extractContents|extractBackground|getX\(|xpos|mouse)' | head -20
