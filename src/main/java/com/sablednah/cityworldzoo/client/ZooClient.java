package com.sablednah.cityworldzoo.client;

import com.sablednah.cityworldzoo.ZooEntities;
import com.sablednah.cityworldzoo.client.model.BrownBearModel;
import com.sablednah.cityworldzoo.client.model.DeerModel;
import com.sablednah.cityworldzoo.client.model.ElephantModel;
import com.sablednah.cityworldzoo.client.model.GiraffeModel;
import com.sablednah.cityworldzoo.client.model.LionModel;
import com.sablednah.cityworldzoo.client.model.MacaqueModel;
import com.sablednah.cityworldzoo.client.model.TigerModel;
import com.sablednah.cityworldzoo.client.model.ZebraModel;
import com.sablednah.cityworldzoo.client.renderer.ZebraRenderer;
import com.sablednah.cityworldzoo.client.renderer.ZooRenderer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.resources.ResourceLocation;

/**
 * The client half: a model layer and a renderer per species. Loaded only on a client ({@code ZooMod} checks
 * the dist before naming this class).
 */
public final class ZooClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        layers();
        renderers();
    }

    private static void layers() {
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.GIRAFFE, GiraffeModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.RHESUS_MACAQUE, MacaqueModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.ZEBRA, ZebraModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.DEER, DeerModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.LION, LionModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.TIGER, TigerModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.ELEPHANT, ElephantModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.BROWN_BEAR, BrownBearModel::createBodyLayer);
    }

    private static void renderers() {
        EntityRendererRegistry.register(ZooEntities.GIRAFFE.entityType(), ctx -> new ZooRenderer<>(ctx,
                new GiraffeModel(ctx.bakeLayer(ZooModelLayers.GIRAFFE)), 1.1F, texture("giraffe"), GiraffeModel.SCALE));
        EntityRendererRegistry.register(ZooEntities.RHESUS_MACAQUE.entityType(), ctx -> new ZooRenderer<>(ctx,
                new MacaqueModel(ctx.bakeLayer(ZooModelLayers.RHESUS_MACAQUE)), 0.35F, texture("rhesus_macaque"), MacaqueModel.SCALE));
        EntityRendererRegistry.register(ZooEntities.DEER.entityType(), ctx -> new ZooRenderer<>(ctx,
                new DeerModel(ctx.bakeLayer(ZooModelLayers.DEER)), 0.6F, texture("deer"), DeerModel.SCALE));
        EntityRendererRegistry.register(ZooEntities.ELEPHANT.entityType(), ctx -> new ZooRenderer<>(ctx,
                new ElephantModel(ctx.bakeLayer(ZooModelLayers.ELEPHANT)), 1.2F, texture("elephant"), ElephantModel.SCALE));
        EntityRendererRegistry.register(ZooEntities.BROWN_BEAR.entityType(), ctx -> new ZooRenderer<>(ctx,
                new BrownBearModel(ctx.bakeLayer(ZooModelLayers.BROWN_BEAR)), 0.9F, texture("brown_bear"), BrownBearModel.SCALE));
        EntityRendererRegistry.register(ZooEntities.ZEBRA.entityType(), ctx -> new ZebraRenderer(ctx,
                new ZebraModel(ctx.bakeLayer(ZooModelLayers.ZEBRA)), 0.75F, texture("zebra"), texture("zebra_bite")));
        EntityRendererRegistry.register(ZooEntities.LION.entityType(), ctx -> new ZooRenderer<>(ctx,
                new LionModel(ctx.bakeLayer(ZooModelLayers.LION)), 0.8F, texture("lion"), LionModel.SCALE));
        EntityRendererRegistry.register(ZooEntities.TIGER.entityType(), ctx -> new ZooRenderer<>(ctx,
                new TigerModel(ctx.bakeLayer(ZooModelLayers.TIGER)), 0.8F, texture("tiger"), TigerModel.SCALE));
    }

    private static ResourceLocation texture(String name) {
        return ZooEntities.id("textures/entity/" + name + ".png");
    }

}
