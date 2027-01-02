CP=$(gradle -q -I .github/cp.gradle printCp --no-daemon | sed -n 's/^CP //p' | paste -sd:)
for j in $(echo "$CP" | tr : ' '); do case $j in *.jar) unzip -Z1 "$j" 2>/dev/null;; esac; done | grep '\.class$' | sed 's/\.class$//;s#/#.#g' | sort -u > /tmp/all
show() { echo "=== $1"; javap -cp "$CP" -protected -constants "$1" | grep -v lambda; }
find1() { grep -E "^net\.minecraft.*\.$1$" /tmp/all; }
for n in AbstractContainerScreen MenuScreens 'MenuScreens\$ScreenConstructor' MenuType 'MenuType\$MenuSupplier' ChannelBuilder SimpleChannel PayloadProtocol PayloadFlow Channel FMLClientSetupEvent IForgeMenuType IContainerFactory PacketDistributor 'CustomPayloadEvent\$Context' MerchantScreen Button 'Button\$Builder'; do
  for c in $(find1 "$n"); do show "$c"; done
done
echo "=== GuiGraphics*"; grep -E '^net\.minecraft\.client\.gui\.GuiGraphics[A-Za-z]*$' /tmp/all
for c in $(grep -E '^net\.minecraft\.client\.gui\.GuiGraphics[A-Za-z]*$' /tmp/all); do echo "=== $c"; javap -cp "$CP" $c | grep -E ' (blit|blitSprite|fill|text|centeredText|item|itemDecorations|drawString|drawCenteredString|renderItem|setTooltipForNextFrame|enableScissor|disableScissor|outline)\('; done
echo "=== menu"; javap -cp "$CP" -protected net.minecraft.world.inventory.AbstractContainerMenu | grep -E 'addSlot|addStandardInventorySlots|addDataSlot|quickMoveStack|stillValid|clickMenuButton|broadcastChanges|removed|AbstractContainerMenu\('
echo "=== open"; javap -cp "$CP" net.minecraft.server.level.ServerPlayer | grep -E 'openMenu|closeContainer'; javap -cp "$CP" net.minecraftforge.common.extensions.IForgeServerPlayer | grep openMenu; javap -cp "$CP" net.minecraft.world.SimpleMenuProvider | grep SimpleMenuProvider
echo "=== buf"; javap -cp "$CP" net.minecraft.network.FriendlyByteBuf | grep -E ' (read|write)(VarInt|Identifier|ResourceLocation|Boolean|Utf)\('
echo "=== sprites"; javap -cp "$CP" -constants net.minecraft.client.renderer.RenderPipelines | grep -E 'GUI_TEXTURED'
