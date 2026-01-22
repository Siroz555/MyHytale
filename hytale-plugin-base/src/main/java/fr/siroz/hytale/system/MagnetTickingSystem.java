package fr.siroz.hytale.system;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.spatial.SpatialResource;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.EntityModule;
import com.hypixel.hytale.server.core.modules.entity.component.ModelComponent;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.item.ItemComponent;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import fr.siroz.hytale.HytalePlugin;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;

public class MagnetTickingSystem extends EntityTickingSystem<EntityStore> {

	private static final double RADIUS = 5;
	private static final double SPEED = 0.05;

	private final List<Ref<EntityStore>> nearby = new ArrayList<>();

	@Override
	public void tick(
			float dt,
			int index,
			@Nonnull ArchetypeChunk<EntityStore> archetypeChunk,
			@Nonnull Store<EntityStore> store,
			@Nonnull CommandBuffer<EntityStore> commandBuffer
	) {
		if (!HytalePlugin.get().getConfig().get().isMagnetEnabled()) return;

		Ref<EntityStore> playerRef = archetypeChunk.getReferenceTo(index);
		//Player player = EntityUtils.toHolder(index, archetypeChunk).getComponent(Player.getComponentType());
		Player player = store.getComponent(playerRef, Player.getComponentType());
		if (player == null) return;

		TransformComponent playerTransform = commandBuffer.getComponent(playerRef, TransformComponent.getComponentType());
		ModelComponent modelcomponent = commandBuffer.getComponent(playerRef, ModelComponent.getComponentType());
		if (playerTransform == null || modelcomponent == null) return;

		Vector3d playerPos = playerTransform.getPosition()
				.clone()
				.add(0, modelcomponent.getModel().getEyeHeight(), 0);

		SpatialResource<Ref<EntityStore>, EntityStore> itemSpatialResource = commandBuffer.getResource(EntityModule.get().getItemSpatialResourceType());
		itemSpatialResource.getSpatialStructure().collect(playerPos, RADIUS, nearby);

		for (Ref<EntityStore> entityStoreRef : nearby) {
			TransformComponent entityPos = commandBuffer.getComponent(entityStoreRef, TransformComponent.getComponentType());
			ItemComponent pickup = commandBuffer.getComponent(entityStoreRef, ItemComponent.getComponentType());
			if (entityPos != null && pickup != null && pickup.canPickUp()) {
				entityPos.getPosition().assign(Vector3d.lerp(entityPos.getPosition(), playerPos, SPEED));
			}
		}
		nearby.clear();
	}

	@Nonnull
	@Override
	public Query<EntityStore> getQuery() {
		return Query.and(Player.getComponentType());
	}
}
