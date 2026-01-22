package fr.siroz.hytale.system;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Holder;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.entity.EntityUtils;
import com.hypixel.hytale.server.core.event.events.ecs.BreakBlockEvent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.NotificationUtil;
import fr.siroz.hytale.HytalePlugin;
import java.awt.Color;
import javax.annotation.Nonnull;

public class BreakBlockEventSystem extends EntityEventSystem<EntityStore, BreakBlockEvent> {

	public BreakBlockEventSystem() {
		super(BreakBlockEvent.class);
	}

	@Override
	public void handle(
			int index,
			@Nonnull ArchetypeChunk<EntityStore> archetypeChunk,
			@Nonnull Store<EntityStore> store,
			@Nonnull CommandBuffer<EntityStore> commandBuffer,
			@Nonnull BreakBlockEvent event
	) {
		if (!HytalePlugin.get().getConfig().get().isNotifyEnabled()) return;

		String blockId = event.getBlockType().getId();
		if ("Empty".equals(blockId)) return;

		Item item = event.getBlockType().getItem();
		if (item == null) return;

		Holder<EntityStore> holder = EntityUtils.toHolder(index, archetypeChunk);
		PlayerRef playerRef = holder.getComponent(PlayerRef.getComponentType());
		if (playerRef == null) return;

		NotificationUtil.sendNotification(
				playerRef.getPacketHandler(), // Server IO -> PacketHandler
				Message.raw(blockId).color(Color.GREEN),
				null,
				new ItemStack(item.getId()).toPacket() // ItemWithAllMetadata
		);
	}

	@Override
	public Query<EntityStore> getQuery() {
		return Query.and(PlayerRef.getComponentType());
	}
}
