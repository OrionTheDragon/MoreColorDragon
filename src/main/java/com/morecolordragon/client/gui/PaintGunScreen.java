package com.morecolordragon.client.gui;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.IceDragonEntity;
import com.iafenvoy.iceandfire.entity.LightningDragonEntity;
import com.morecolordragon.MoreColorDragon;
import com.morecolordragon.mechanics.DragonVariantConfig;
import com.morecolordragon.network.PaintDragonPayload;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Quaternionf;

import java.util.List;

public class PaintGunScreen extends Screen {

    public static PaintGunScreen activeScreen = null;

    private static final Identifier BACKGROUND = Identifier.of(MoreColorDragon.MOD_ID, "textures/gui/gun_interface_background.png");
    private final DragonBaseEntity dragon;

    private int bgX;
    private int bgY;
    private int bgWidth;
    private int bgHeight;
    private float uiScale;

    // Current selections
    private String selectedAbdomen = "";
    private String selectedBack = "";
    private String selectedSides = "";
    private String selectedLeftEye = "";
    private String selectedRightEye = "";

    // Tabs
    private enum Tab { ABDOMEN, BACK, SIDES, LEFT_EYE, RIGHT_EYE, PREVIEW }
    private Tab currentTab = Tab.SIDES;

    // Colors list pagination
    private List<String> currentColorsList;
    private int listScrollOffset = 0;
    private boolean showAllElements = false;

    // Preview variables
    private float previewYaw = -45.0f;
    private float previewPitch = 0.0f;
    private float previewScale = 25.0f;
    private float previewOffsetX = 0.0f;
    private float previewOffsetY = 0.0f;

    private CheckboxWidget showAllCheckbox;
    private ButtonWidget applyButton;
    private ButtonWidget resetButton;
    private ButtonWidget washButton;
    
    // Tab buttons
    private ButtonWidget tabAbdomen;
    private ButtonWidget tabBack;
    private ButtonWidget tabSides;
    private ButtonWidget tabLeftEye;
    private ButtonWidget tabRightEye;
    private ButtonWidget tabPreview;
    
    // Preview controls
    private ButtonWidget btnZoomIn, btnZoomOut, btnRotL, btnRotR, btnRotU, btnRotD, btnPanU, btnPanD, btnPanL, btnPanR;

    public PaintGunScreen(DragonBaseEntity dragon) {
        super(Text.translatable("screen.morecolordragon.paint_gun"));
        this.dragon = dragon;
        updateColorList();
    }

    @Override
    protected void init() {
        super.init();
        activeScreen = this;
        
        // Calculate aspect-ratio-preserving scale for full screen
        this.uiScale = Math.min((float) this.width / 286.0f, (float) this.height / 512.0f);
        if (this.uiScale > 1.5f) this.uiScale = 1.5f; 
        if (this.uiScale * 512.0f > this.height) {
            this.uiScale = (float) this.height / 512.0f;
        }

        this.bgWidth = (int) (286 * uiScale);
        this.bgHeight = (int) (512 * uiScale);
        this.bgX = (this.width - this.bgWidth) / 2;
        this.bgY = (this.height - this.bgHeight) / 2;

        int buttonY = this.bgY + this.bgHeight - 30;

        this.applyButton = ButtonWidget.builder(Text.translatable("button.morecolordragon.apply"), btn -> {
            PacketDistributor.sendToServer(new PaintDragonPayload(
                    dragon.getUuid(), false, selectedAbdomen, selectedBack, selectedSides, selectedLeftEye, selectedRightEye
            ));
            this.close();
        }).dimensions(this.bgX + 10, buttonY, 60, 20).build();
        this.addDrawableChild(this.applyButton);

        this.resetButton = ButtonWidget.builder(Text.translatable("button.morecolordragon.reset"), btn -> {
            this.selectedAbdomen = "";
            this.selectedBack = "";
            this.selectedSides = "";
            this.selectedLeftEye = "";
            this.selectedRightEye = "";
        }).dimensions(this.bgX + 80, buttonY, 60, 20).build();
        this.addDrawableChild(this.resetButton);

        this.washButton = ButtonWidget.builder(Text.translatable("button.morecolordragon.wash"), btn -> {
            PacketDistributor.sendToServer(new PaintDragonPayload(
                    dragon.getUuid(), true, "", "", "", "", ""
            ));
            this.close();
        }).dimensions(this.bgX + 150, buttonY, 90, 20).build();
        
        // Disable wash button if no water bucket
        boolean hasBucket = false;
        if (this.client != null && this.client.player != null) {
            for (int i = 0; i < this.client.player.getInventory().main.size(); i++) {
                if (this.client.player.getInventory().main.get(i).getItem() == net.minecraft.item.Items.WATER_BUCKET) {
                    hasBucket = true;
                    break;
                }
            }
        }
        this.washButton.active = hasBucket;
        this.addDrawableChild(this.washButton);

        this.showAllCheckbox = CheckboxWidget.builder(Text.translatable("checkbox.morecolordragon.show_all"), this.client.textRenderer)
                .pos(this.bgX + 10, this.bgY + (int)(380 * uiScale))
                .checked(this.showAllElements)
                .callback((checkbox, checked) -> {
                    this.showAllElements = checked;
                    this.listScrollOffset = 0;
                    updateColorList();
                })
                .build();
        this.addDrawableChild(this.showAllCheckbox);

        // Tab buttons (left side)
        int tabX = this.bgX - 85;
        this.tabAbdomen = ButtonWidget.builder(Text.translatable("tab.morecolordragon.abdomen"), btn -> setTab(Tab.ABDOMEN)).dimensions(tabX, this.bgY + 20, 80, 20).build();
        this.tabBack = ButtonWidget.builder(Text.translatable("tab.morecolordragon.back"), btn -> setTab(Tab.BACK)).dimensions(tabX, this.bgY + 45, 80, 20).build();
        this.tabSides = ButtonWidget.builder(Text.translatable("tab.morecolordragon.sides"), btn -> setTab(Tab.SIDES)).dimensions(tabX, this.bgY + 70, 80, 20).build();
        this.tabLeftEye = ButtonWidget.builder(Text.translatable("tab.morecolordragon.left_eye"), btn -> setTab(Tab.LEFT_EYE)).dimensions(tabX, this.bgY + 95, 80, 20).build();
        this.tabRightEye = ButtonWidget.builder(Text.translatable("tab.morecolordragon.right_eye"), btn -> setTab(Tab.RIGHT_EYE)).dimensions(tabX, this.bgY + 120, 80, 20).build();
        this.tabPreview = ButtonWidget.builder(Text.translatable("tab.morecolordragon.preview"), btn -> setTab(Tab.PREVIEW)).dimensions(tabX, this.bgY + 145, 80, 20).build();
        
        this.addDrawableChild(this.tabAbdomen);
        this.addDrawableChild(this.tabBack);
        this.addDrawableChild(this.tabSides);
        this.addDrawableChild(this.tabLeftEye);
        this.addDrawableChild(this.tabRightEye);
        this.addDrawableChild(this.tabPreview);

        // Preview controls
        int pCenterX = this.bgX + this.bgWidth / 2;
        int pCenterY = this.bgY + this.bgHeight - 60;

        // Zoom
        this.btnZoomIn = ButtonWidget.builder(Text.literal("+"), btn -> previewScale += 5).dimensions(pCenterX - 110, pCenterY - 10, 20, 20).build();
        this.btnZoomOut = ButtonWidget.builder(Text.literal("-"), btn -> previewScale = Math.max(5, previewScale - 5)).dimensions(pCenterX - 80, pCenterY - 10, 20, 20).build();

        // Rotate
        this.btnRotL = ButtonWidget.builder(Text.literal("◀"), btn -> previewYaw += 15).dimensions(pCenterX - 40, pCenterY - 10, 20, 20).build();
        this.btnRotR = ButtonWidget.builder(Text.literal("▶"), btn -> previewYaw -= 15).dimensions(pCenterX + 20, pCenterY - 10, 20, 20).build();
        this.btnRotU = ButtonWidget.builder(Text.literal("▲"), btn -> previewPitch -= 10).dimensions(pCenterX - 10, pCenterY - 30, 20, 20).build();
        this.btnRotD = ButtonWidget.builder(Text.literal("▼"), btn -> previewPitch += 10).dimensions(pCenterX - 10, pCenterY - 10, 20, 20).build();

        // Pan
        this.btnPanU = ButtonWidget.builder(Text.literal("W"), btn -> previewOffsetY -= 10).dimensions(pCenterX + 80, pCenterY - 30, 20, 20).build();
        this.btnPanD = ButtonWidget.builder(Text.literal("S"), btn -> previewOffsetY += 10).dimensions(pCenterX + 80, pCenterY - 10, 20, 20).build();
        this.btnPanL = ButtonWidget.builder(Text.literal("A"), btn -> previewOffsetX -= 10).dimensions(pCenterX + 60, pCenterY - 10, 20, 20).build();
        this.btnPanR = ButtonWidget.builder(Text.literal("D"), btn -> previewOffsetX += 10).dimensions(pCenterX + 100, pCenterY - 10, 20, 20).build();
        
        this.addDrawableChild(this.btnZoomIn);
        this.addDrawableChild(this.btnZoomOut);
        this.addDrawableChild(this.btnRotL);
        this.addDrawableChild(this.btnRotR);
        this.addDrawableChild(this.btnRotU);
        this.addDrawableChild(this.btnRotD);
        this.addDrawableChild(this.btnPanU);
        this.addDrawableChild(this.btnPanD);
        this.addDrawableChild(this.btnPanL);
        this.addDrawableChild(this.btnPanR);
        
        updateVisibility();
    }

    private void setTab(Tab tab) {
        this.currentTab = tab;
        this.listScrollOffset = 0;
        updateColorList();
        updateVisibility();
    }
    
    private void updateVisibility() {
        boolean isPreview = (this.currentTab == Tab.PREVIEW);
        
        // Hide/show color controls
        this.applyButton.visible = !isPreview;
        this.resetButton.visible = !isPreview;
        this.washButton.visible = !isPreview;
        this.showAllCheckbox.visible = !isPreview;
        
        // Hide/show preview controls
        this.btnZoomIn.visible = isPreview;
        this.btnZoomOut.visible = isPreview;
        this.btnRotL.visible = isPreview;
        this.btnRotR.visible = isPreview;
        this.btnRotU.visible = isPreview;
        this.btnRotD.visible = isPreview;
        this.btnPanU.visible = isPreview;
        this.btnPanD.visible = isPreview;
        this.btnPanL.visible = isPreview;
        this.btnPanR.visible = isPreview;
    }

    private void updateColorList() {
        if (showAllElements) {
            if (currentTab == Tab.LEFT_EYE || currentTab == Tab.RIGHT_EYE) {
                currentColorsList = DragonVariantConfig.getAllEyeColors();
            } else {
                currentColorsList = DragonVariantConfig.getAllColors();
            }
        } else {
            String type = "firedragon";
            if (dragon instanceof IceDragonEntity) type = "icedragon";
            else if (dragon instanceof LightningDragonEntity) type = "lightningdragon";
            
            if (currentTab == Tab.LEFT_EYE || currentTab == Tab.RIGHT_EYE) {
                currentColorsList = DragonVariantConfig.getAvailableEyeColors(type);
            } else {
                currentColorsList = DragonVariantConfig.getAvailableColors(type);
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // 1. Draw background FIRST so it doesn't overlap widgets!
        context.drawTexture(BACKGROUND, this.bgX, this.bgY, this.bgWidth, this.bgHeight, 0.0f, 0.0f, 286, 512, 286, 512);

        // 2. Darken the background slightly so text is readable
        context.fill(this.bgX, this.bgY, this.bgX + this.bgWidth, this.bgY + this.bgHeight, 0x88000000);

        // 3. Draw widgets on top of background
        super.render(context, mouseX, mouseY, delta);

        // Draw title
        context.drawCenteredTextWithShadow(this.client.textRenderer, this.title, this.width / 2, this.bgY - 15, 0xffffff);
        
        if (currentTab == Tab.PREVIEW) {
            // ONLY draw the dragon preview!
            int pCenterX = this.bgX + this.bgWidth / 2 + (int)previewOffsetX;
            int pCenterY = this.bgY + this.bgHeight / 2 + (int)previewOffsetY;
            
            RenderSystem.setShader(net.minecraft.client.render.GameRenderer::getPositionTexProgram);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            
            Quaternionf rotation = new Quaternionf()
                .rotateZ((float) Math.PI)
                .rotateX(previewPitch * 0.017453292F)
                .rotateY(previewYaw * 0.017453292F);
            
            net.minecraft.client.gui.screen.ingame.InventoryScreen.drawEntity(
                context, 
                pCenterX, 
                pCenterY, 
                this.previewScale * this.uiScale, 
                new org.joml.Vector3f(0, 0, 0), 
                rotation, 
                null, 
                this.dragon
            );
            return;
        }

        // Draw Tabs text if we are on a color tab
        String tabName = currentTab == Tab.PREVIEW ? "preview" : currentTab.name().toLowerCase();
        context.drawText(this.client.textRenderer, Text.translatable("tab.morecolordragon." + tabName), this.bgX + 20, this.bgY + 20, 0xffffff, true);

        // Draw Color List
        int listY = this.bgY + 50;
        int listCount = (int)(15 * (this.bgHeight / 512.0f));
        if (listCount < 5) listCount = 5;
        if (listCount > 25) listCount = 25;
        
        for (int i = listScrollOffset; i < Math.min(currentColorsList.size(), listScrollOffset + listCount); i++) {
            String color = currentColorsList.get(i);
            int itemY = listY + (i - listScrollOffset) * 20;
            
            boolean isSelected = false;
            switch(currentTab) {
                case ABDOMEN: isSelected = color.equals(selectedAbdomen); break;
                case BACK: isSelected = color.equals(selectedBack); break;
                case SIDES: isSelected = color.equals(selectedSides); break;
                case LEFT_EYE: isSelected = color.equals(selectedLeftEye); break; 
                case RIGHT_EYE: isSelected = color.equals(selectedRightEye); break; 
            }

            if (isSelected) {
                context.fill(this.bgX + 15, itemY - 2, this.bgX + (int)(250 * uiScale), itemY + 12, 0x80ffffff);
            }

            context.drawText(this.client.textRenderer, Text.translatable("color.morecolordragon." + color), this.bgX + 20, itemY, 0xffffff, true);
        }

        // Draw original genetic colors text
        com.morecolordragon.client.ClientColorCache.ColorData data = com.morecolordragon.client.ClientColorCache.get(dragon.getUuid());
        if (data != null) {
            Text textLabel = Text.translatable("text.morecolordragon.original_color").append(": ");
            if (currentTab == Tab.LEFT_EYE || currentTab == Tab.RIGHT_EYE) {
                textLabel = textLabel.copy()
                        .append(Text.translatable("color.morecolordragon." + (currentTab == Tab.LEFT_EYE ? data.origLeftEye : data.origRightEye)));
            } else {
                String origColor = "";
                switch(currentTab) {
                    case ABDOMEN: origColor = data.origAbdomen; break;
                    case BACK: origColor = data.origBack; break;
                    case SIDES: origColor = data.origSides; break;
                    default: break;
                }
                textLabel = textLabel.copy().append(Text.translatable("color.morecolordragon." + origColor));
            }
            context.drawText(this.client.textRenderer, textLabel, this.bgX + 10, this.bgY + this.bgHeight - 60, 0xaaaaaa, false);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (currentTab != Tab.PREVIEW && mouseX >= this.bgX + 10 && mouseX <= this.bgX + (int)(250 * uiScale)) {
            // Scrolling list
            if (verticalAmount > 0 && listScrollOffset > 0) listScrollOffset--;
            if (verticalAmount < 0 && listScrollOffset < currentColorsList.size() - 5) listScrollOffset++;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (currentTab != Tab.PREVIEW && button == 0 && mouseX >= this.bgX + 10 && mouseX <= this.bgX + (int)(250 * uiScale)) {
            int listY = this.bgY + 50;
            int listCount = (int)(15 * (this.bgHeight / 512.0f));
            if (listCount < 5) listCount = 5;
            if (listCount > 25) listCount = 25;
            
            for (int i = listScrollOffset; i < Math.min(currentColorsList.size(), listScrollOffset + listCount); i++) {
                int itemY = listY + (i - listScrollOffset) * 20;
                if (mouseY >= itemY - 2 && mouseY <= itemY + 12) {
                    String color = currentColorsList.get(i);
                    switch(currentTab) {
                        case ABDOMEN: selectedAbdomen = color; break;
                        case BACK: selectedBack = color; break;
                        case SIDES: selectedSides = color; break;
                        case LEFT_EYE: selectedLeftEye = color; break;
                        case RIGHT_EYE: selectedRightEye = color; break;
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void removed() {
        super.removed();
        if (activeScreen == this) {
            activeScreen = null;
        }
    }

    public DragonBaseEntity getDragon() { return dragon; }
    public String getSelectedAbdomen() { return selectedAbdomen; }
    public String getSelectedBack() { return selectedBack; }
    public String getSelectedSides() { return selectedSides; }
    public String getSelectedLeftEye() { return selectedLeftEye; }
    public String getSelectedRightEye() { return selectedRightEye; }

}
