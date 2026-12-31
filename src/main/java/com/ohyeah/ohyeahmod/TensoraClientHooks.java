package com.ohyeah.ohyeahmod;

import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;

/**
 * 公共实体到客户端反馈的隔离层。
 *
 * <p>公共代码只依赖本类，不引用任何客户端类型；客户端入口在初始化时注入处理器，
 * 专用服务器保持无操作实现。</p>
 */
public final class TensoraClientHooks {
    public interface Handler {
        void tickClient(TensoraEntity entity);

        void handleEntityEvent(TensoraEntity entity, byte status);
    }

    private static final Handler NOOP = new Handler() {
        @Override
        public void tickClient(TensoraEntity entity) {
        }

        @Override
        public void handleEntityEvent(TensoraEntity entity, byte status) {
        }
    };

    private static volatile Handler handler = NOOP;

    private TensoraClientHooks() {
    }

    public static void setHandler(Handler newHandler) {
        handler = newHandler == null ? NOOP : newHandler;
    }

    public static void tickClient(TensoraEntity entity) {
        handler.tickClient(entity);
    }

    public static void handleEntityEvent(TensoraEntity entity, byte status) {
        handler.handleEntityEvent(entity, status);
    }
}
