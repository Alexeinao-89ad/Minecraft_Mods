package com.alex.cafeteria.client;

import com.alex.cafeteria.VitrinaBlock;
import com.alex.cafeteria.VitrinaBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Dibuja los objetos en las dos baldas de la vitrina. */
public class VitrinaRenderer implements BlockEntityRenderer<VitrinaBlockEntity> {
    // x, y, z dentro del bloque (mirando al norte): dos abajo y dos arriba
    private static final double[][] SITIOS = {
            {5, 3.6, 8}, {11, 3.6, 8}, {5, 10.1, 8}, {11, 10.1, 8}};

    private final ItemRenderer objetos;

    public VitrinaRenderer(BlockEntityRendererProvider.Context contexto) {
        this.objetos = contexto.getItemRenderer();
    }

    @Override
    public void render(VitrinaBlockEntity vitrina, float parcial, PoseStack pose, MultiBufferSource buffer,
                       int luz, int overlay) {
        float giro = vitrina.getBlockState().getValue(VitrinaBlock.FACING).toYRot();
        for (int i = 0; i < VitrinaBlockEntity.HUECOS; i++) {
            ItemStack s = vitrina.getItem(i);
            if (s.isEmpty()) {
                continue;
            }
            pose.pushPose();
            pose.translate(0.5, 0.0, 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(180 - giro));
            pose.translate(SITIOS[i][0] / 16 - 0.5, SITIOS[i][1] / 16, SITIOS[i][2] / 16 - 0.5);
            pose.scale(0.7f, 0.7f, 0.7f);
            objetos.renderStatic(s, ItemDisplayContext.GROUND, luz, OverlayTexture.NO_OVERLAY,
                    pose, buffer, vitrina.getLevel(), i);
            pose.popPose();
        }
    }
}
