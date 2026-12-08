package dev.octotrims.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;

public class RigTrimLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation NETHERITE_RIG =
            ResourceLocation.fromNamespaceAndPath("tentaworks", "netherite_tentacle_rig");

    private final HumanoidModel<T> trimModel;

    public RigTrimLayer(RenderLayerParent<T, M> parent, HumanoidModel<T> trimModel) {
        super(parent);
        this.trimModel = trimModel;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int light, T entity,
                       float limbSwing, float limbSwingAmount, float partialTick,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.getPose() == Pose.SLEEPING) return;

        ItemStack stack = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (!(stack.getItem() instanceof ArmorItem armor)) return;
        if (!NETHERITE_RIG.equals(BuiltInRegistries.ITEM.getKey(armor))) return;

        ArmorTrim trim = stack.get(DataComponents.TRIM);
        if (trim == null) return;

        getParentModel().copyPropertiesTo(trimModel);
        trimModel.setAllVisible(false);
        trimModel.body.visible = true;
        trimModel.rightArm.visible = true;
        trimModel.leftArm.visible = true;

        TextureAtlasSprite sprite = Minecraft.getInstance().getModelManager()
                .getAtlas(Sheets.ARMOR_TRIMS_SHEET)
                .getSprite(trim.outerTexture(armor.getMaterial()));
        VertexConsumer vc = sprite.wrap(
                buffer.getBuffer(Sheets.armorTrimsSheet(trim.pattern().value().decal())));
        trimModel.renderToBuffer(poseStack, vc, light, OverlayTexture.NO_OVERLAY);
    }
}
