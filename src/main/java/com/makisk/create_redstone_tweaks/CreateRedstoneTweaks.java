package com.makisk.create_redstone_tweaks;

import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import com.makisk.create_redstone_tweaks.network.FrogportRedstonePacket;

import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import java.util.function.Supplier;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.AllBlockEntityTypes;
import com.makisk.create_redstone_tweaks.display.FrogportRedstoneDisplaySource;

@Mod("create_redstone_tweaks")
public class CreateRedstoneTweaks {
    
    public static final DeferredRegister<DisplaySource> DISPLAY_SOURCES = DeferredRegister.create(CreateBuiltInRegistries.DISPLAY_SOURCE.key(), "create_redstone_tweaks");
    public static final Supplier<DisplaySource> FROGPORT_SOURCE = DISPLAY_SOURCES.register("frogport_redstone", FrogportRedstoneDisplaySource::new);

    public CreateRedstoneTweaks(IEventBus modEventBus) {
        modEventBus.addListener(this::registerPackets);
        modEventBus.addListener(this::onCommonSetup);
        DISPLAY_SOURCES.register(modEventBus);
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DisplaySource.BY_BLOCK_ENTITY.add(AllBlockEntityTypes.PACKAGE_FROGPORT.get(), FROGPORT_SOURCE.get());
        });
    }

    private void registerPackets(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("1.0.0");
        registrar.playToServer(
            FrogportRedstonePacket.TYPE,
            FrogportRedstonePacket.STREAM_CODEC,
            FrogportRedstonePacket::handle
        );
    }
}
