package com.sablednah.cityworldzoo.client;

import java.util.function.Supplier;

import com.sablednah.cityworldzoo.ZooEntities;
import com.sablednah.cityworldzoo.client.model.BrownBearModel;
import com.sablednah.cityworldzoo.client.model.DeerModel;
import com.sablednah.cityworldzoo.client.model.ElephantModel;
import com.sablednah.cityworldzoo.client.model.GiraffeModel;
import com.sablednah.cityworldzoo.client.model.LionModel;
import com.sablednah.cityworldzoo.client.model.MacaqueModel;
import com.sablednah.cityworldzoo.client.model.TigerModel;
import com.sablednah.cityworldzoo.client.model.ZebraModel;
import com.sablednah.cityworldzoo.client.renderer.ElephantRenderer;
import com.sablednah.cityworldzoo.client.renderer.GiraffeRenderer;
import com.sablednah.cityworldzoo.client.renderer.MacaqueRenderer;
import com.sablednah.cityworldzoo.client.renderer.ZebraRenderer;
import com.sablednah.cityworldzoo.client.renderer.ZooRenderer;
import com.sablednah.cityworldzoo.entity.ZooAnimal;

import java.util.function.Function;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

/**
 * The client half: a model layer pair and a renderer per species. Fabric's client entrypoint, so it is
 * loaded only on a client.
 */
public final class ZooClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        layers();
        renderers();
    }

    private static void layers() {
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.GIRAFFE, GiraffeModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.GIRAFFE_BABY, GiraffeModel::createBabyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.RHESUS_MACAQUE, MacaqueModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.RHESUS_MACAQUE_BABY, MacaqueModel::createBabyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.ZEBRA, ZebraModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.ZEBRA_BABY, ZebraModel::createBabyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.DEER, DeerModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.DEER_BABY, DeerModel::createBabyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.LION, LionModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.LION_BABY, LionModel::createBabyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.TIGER, TigerModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.TIGER_BABY, TigerModel::createBabyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.ELEPHANT, ElephantModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.ELEPHANT_BABY, ElephantModel::createBabyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.BROWN_BEAR, BrownBearModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZooModelLayers.BROWN_BEAR_BABY, BrownBearModel::createBabyLayer);
    }

    private static void renderers() {
        EntityRendererRegistry.register(ZooEntities.GIRAFFE.entityType(), ctx -> new GiraffeRenderer(ctx,
                new GiraffeModel(ctx.bakeLayer(ZooModelLayers.GIRAFFE)), new GiraffeModel(ctx.bakeLayer(ZooModelLayers.GIRAFFE_BABY)), 1.1F, texture("giraffe")));
        EntityRendererRegistry.register(ZooEntities.RHESUS_MACAQUE.entityType(), ctx -> new MacaqueRenderer(ctx,
                new MacaqueModel(ctx.bakeLayer(ZooModelLayers.RHESUS_MACAQUE)), new MacaqueModel(ctx.bakeLayer(ZooModelLayers.RHESUS_MACAQUE_BABY)), 0.35F, texture("rhesus_macaque")));
        plain(ZooEntities.DEER, DeerModel::new, ZooModelLayers.DEER, ZooModelLayers.DEER_BABY, 0.6F);
        EntityRendererRegistry.register(ZooEntities.ELEPHANT.entityType(), ctx -> new ElephantRenderer(ctx,
                new ElephantModel(ctx.bakeLayer(ZooModelLayers.ELEPHANT)), new ElephantModel(ctx.bakeLayer(ZooModelLayers.ELEPHANT_BABY)), 1.2F, texture("elephant")));
        plain(ZooEntities.BROWN_BEAR, BrownBearModel::new, ZooModelLayers.BROWN_BEAR, ZooModelLayers.BROWN_BEAR_BABY, 0.9F);
        EntityRendererRegistry.register(ZooEntities.ZEBRA.entityType(), ctx -> new ZebraRenderer(ctx,
                new ZebraModel(ctx.bakeLayer(ZooModelLayers.ZEBRA)), new ZebraModel(ctx.bakeLayer(ZooModelLayers.ZEBRA_BABY)), 0.75F,
                texture("zebra"), texture("zebra_bite")));
        plain(ZooEntities.LION, LionModel::new, ZooModelLayers.LION, ZooModelLayers.LION_BABY, 0.8F);
        plain(ZooEntities.TIGER, TigerModel::new, ZooModelLayers.TIGER, ZooModelLayers.TIGER_BABY, 0.8F);
    }

    private static Identifier texture(String name) {
        return ZooEntities.id("textures/entity/" + name + ".png");
    }

    private static <T extends ZooAnimal, M extends EntityModel<? super LivingEntityRenderState>> void plain(
            ZooEntities.Species<T> species, Function<ModelPart, M> model,
            ModelLayerLocation adult, ModelLayerLocation baby, float shadow) {
        register(species, model, model, adult, baby, shadow, texture(species.id()), texture(species.id()), LivingEntityRenderState::new);
    }

    private static <T extends ZooAnimal, S extends LivingEntityRenderState, M extends EntityModel<? super S>> void register(
            ZooEntities.Species<T> species, Function<ModelPart, ? extends M> adultModel,
            Function<ModelPart, ? extends M> babyModel, ModelLayerLocation adult, ModelLayerLocation baby, float shadow,
            Identifier texture, Identifier babyTexture, Supplier<S> state) {
        EntityRendererRegistry.register(species.entityType(), ctx -> new ZooRenderer<T, S, M>(ctx,
                adultModel.apply(ctx.bakeLayer(adult)), babyModel.apply(ctx.bakeLayer(baby)), shadow, texture, babyTexture, state));
    }

}
