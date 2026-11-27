package org.agmas.harpymodloader.client.instinct.observer;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.WatheRoles;
import dev.doctor4t.wathe.api.client.appearance.ObserverRoleDisplayApi;
import dev.doctor4t.wathe.api.instinct.InstinctApi;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.client.WatheClient;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.agmas.harpymodloader.Harpymodloader;

public final class ObserverRoleColorInstinctHandler {
    /*
     * 非存活观察者的职业色透视是“全局观察视角”的规则。
     * 它必须压过所有扩展职业/词条自己的本能颜色，否则像 Jester、双重人格这类
     * 死后仍保留职业或运行态数据的玩家，会先返回自己的颜色并让 InstinctApi 短路。
     */
    private static final int PRIORITY_OBSERVER_ROLE_COLOR = ObserverRoleDisplayApi.OBSERVER_INSTINCT_PRIORITY;

    private ObserverRoleColorInstinctHandler() {
    }

    public static void register() {
        InstinctApi.registerAvailability(Identifier.of(Harpymodloader.MOD_ID, "observer_role_color_availability"), PRIORITY_OBSERVER_ROLE_COLOR, viewer -> {
            /*
             * 观察者透视只看“非存活旁观/创造 + 本能键输入”。
             * 这里不检查职业身份，确保死亡后的任意职业都会切换到统一的观察者本能。
             */
            if (GameFunctions.isPlayerSpectatingOrCreative(viewer) && WatheClient.isInstinctInputActive()) {
                return InstinctApi.AvailabilityResult.ENABLE;
            }
            return InstinctApi.AvailabilityResult.PASS;
        });

        InstinctApi.registerHighlight(Identifier.of(Harpymodloader.MOD_ID, "observer_role_color"), PRIORITY_OBSERVER_ROLE_COLOR, (viewer, target) -> {
            if (!(target instanceof PlayerEntity targetPlayer)) {
                return InstinctApi.HighlightResult.pass();
            }
            if (!WatheClient.isInstinctEnabled()) {
                return InstinctApi.HighlightResult.pass();
            }
            if (!GameFunctions.isPlayerSpectatingOrCreative(viewer) || !GameFunctions.isPlayerAliveAndSurvival(targetPlayer)) {
                return InstinctApi.HighlightResult.pass();
            }

            /*
             * 先取得当前有效职业，再通过 Wathe 的观察者显示接口解析临时身体身份。
             * 扩展在接口内部用普通 priority 覆盖，避免和观察者最高优先级争抢注册顺序。
             */
            GameWorldComponent gameWorld = GameWorldComponent.KEY.get(viewer.getWorld());
            Role role = ObserverRoleDisplayApi.resolvePlayerDisplay(viewer, targetPlayer,
                    gameWorld.getRole(targetPlayer)).role();
            return InstinctApi.HighlightResult.color(role == null ? WatheRoles.CIVILIAN.color() : role.color());
        });
    }
}
