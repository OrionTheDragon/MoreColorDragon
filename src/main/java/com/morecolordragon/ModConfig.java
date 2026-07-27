package com.morecolordragon;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class ModConfig {

    public static class Common {
        public final ModConfigSpec.BooleanValue disableElementCheck;
        public final ModConfigSpec.IntValue geneInfluenceStrength;

        public Common(ModConfigSpec.Builder builder) {
            builder.push("Genetics");
            
            disableElementCheck = builder
                    .comment("If true, naturally spawned dragons can get any color from any element (e.g. fire can get ice colors).")
                    .translation("morecolordragon.config.disableElementCheck")
                    .define("disableElementCheck", false);
                    
            geneInfluenceStrength = builder
                    .comment("The probability (0-100%) that a baby inherits a gene from its parents. 0% means full random mutations.")
                    .translation("morecolordragon.config.geneInfluenceStrength")
                    .defineInRange("geneInfluenceStrength", 100, 0, 100);

            builder.pop();
        }
    }

    public static final ModConfigSpec COMMON_SPEC;
    public static final Common COMMON;

    static {
        final Pair<Common, ModConfigSpec> specPair = new ModConfigSpec.Builder().configure(Common::new);
        COMMON_SPEC = specPair.getRight();
        COMMON = specPair.getLeft();
    }
}
