package com.example.helper;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class WorkerManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private final Map<String, WorkerMode> workers = new ConcurrentHashMap<>();
	private final Map<String, Integer> patrolIndex = new ConcurrentHashMap<>();
	private final Path configPath;
	private long tick;

	public WorkerManager(Path configPath) {
		this.configPath = configPath;
		load();
		if (workers.isEmpty()) {
			workers.put("godzillaz", WorkerMode.IDLE);
			workers.put("rg", WorkerMode.IDLE);
			save();
		}
	}

	public Set<String> workerNames() {
		return workers.keySet();
	}

	public boolean addWorker(String name) {
		String key = name.toLowerCase(Locale.ROOT);
		if (!key.matches("[a-z0-9_]{1,16}") || key.equals(HelperMod.OWNER.toLowerCase(Locale.ROOT))) {
			return false;
		}
		if (workers.putIfAbsent(key, WorkerMode.IDLE) != null) {
			return false;
		}
		save();
		return true;
	}

	public boolean removeWorker(String name) {
		boolean removed = workers.remove(name.toLowerCase(Locale.ROOT)) != null;
		if (removed) {
			save();
		}
		return removed;
	}

	public boolean setMode(String name, WorkerMode mode) {
		String key = name.toLowerCase(Locale.ROOT);
		if (!workers.containsKey(key)) {
			return false;
		}
		workers.put(key, mode);
		save();
		return true;
	}

	public WorkerMode modeOf(String name) {
		return workers.getOrDefault(name.toLowerCase(Locale.ROOT), WorkerMode.IDLE);
	}

	public Map<String, WorkerMode> snapshot() {
		return Map.copyOf(workers);
	}

	public boolean isOnline(MinecraftServer server, String name) {
		return findPlayer(server, name) != null;
	}

	public void tick(MinecraftServer server) {
		tick++;
		ServerPlayer owner = findPlayer(server, HelperMod.OWNER);
		for (Map.Entry<String, WorkerMode> entry : workers.entrySet()) {
			ServerPlayer worker = findPlayer(server, entry.getKey());
			if (worker == null) {
				continue;
			}
			switch (entry.getValue()) {
				case FOLLOW -> follow(owner, worker);
				case GATHER -> gather(worker);
				case MINE -> mine(worker);
				case PATROL -> patrol(owner, worker, entry.getKey());
				case GUARD -> guard(owner, worker);
				case IDLE -> {
				}
			}
		}
	}

	private static ServerPlayer findPlayer(MinecraftServer server, String name) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			if (player.getGameProfile().name().equalsIgnoreCase(name)) {
				return player;
			}
		}
		return null;
	}

	private void follow(ServerPlayer owner, ServerPlayer worker) {
		if (owner == null || tick % 20 != 0) {
			return;
		}
		double dx = worker.position().x - owner.position().x;
		double dz = worker.position().z - owner.position().z;
		double distance = Math.sqrt(dx * dx + dz * dz);
		if (distance > 3.0) {
			double scale = 2.0 / Math.max(distance, 0.001);
			double x = owner.position().x + dx * scale;
			double z = owner.position().z + dz * scale;
			worker.teleportTo(x, owner.position().y, z);
		}
	}

	private void gather(ServerPlayer worker) {
		if (tick % 10 != 0) {
			return;
		}
		ServerLevel level = worker.level();
		AABB area = worker.getBoundingBox().inflate(16.0);
		ItemEntity nearest = null;
		double nearestDistance = Double.MAX_VALUE;
		for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, area)) {
			double distance = item.distanceToSqr(worker);
			if (distance < nearestDistance) {
				nearest = item;
				nearestDistance = distance;
			}
		}
		if (nearest == null) {
			return;
		}
		if (nearestDistance > 9.0) {
			worker.teleportTo(nearest.position().x, nearest.position().y, nearest.position().z);
			return;
		}
		if (!worker.getInventory().add(nearest.getItem().copy())) {
			worker.getInventory().placeItemBackInInventory(nearest.getItem().copy());
		}
		nearest.discard();
	}

	private void mine(ServerPlayer worker) {
		if (tick % 20 != 0) {
			return;
		}
		ServerLevel level = worker.level();
		BlockPos origin = worker.blockPosition();
		for (int radius = 1; radius <= 4; radius++) {
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					for (int dy = -1; dy <= 2; dy++) {
						BlockPos pos = origin.offset(dx, dy, dz);
						BlockState state = level.getBlockState(pos);
						if (isMineable(state) && worker.gameMode.destroyBlock(pos)) {
							return;
						}
					}
				}
			}
		}
	}

	private static boolean isMineable(BlockState state) {
		return !state.isAir()
			&& (state.is(BlockTags.LOGS)
				|| state.is(BlockTags.BASE_STONE_OVERWORLD)
				|| state.is(BlockTags.DIRT)
				|| state.is(BlockTags.SAND)
				|| state.is(BlockTags.COPPER_ORES)
				|| state.is(BlockTags.IRON_ORES)
				|| state.is(BlockTags.GOLD_ORES));
	}

	private void patrol(ServerPlayer owner, ServerPlayer worker, String name) {
		if (owner == null || tick % 40 != 0) {
			return;
		}
		int index = patrolIndex.merge(name, 1, Integer::sum) % 8;
		double angle = index * Math.PI / 4.0;
		double x = owner.position().x + Math.cos(angle) * 5.0;
		double z = owner.position().z + Math.sin(angle) * 5.0;
		worker.teleportTo(x, owner.position().y, z);
	}

	private void guard(ServerPlayer owner, ServerPlayer worker) {
		if (owner == null || tick % 20 != 0) {
			return;
		}
		ServerLevel level = worker.level();
		Mob nearest = null;
		double nearestDistance = Double.MAX_VALUE;
		for (Mob mob : level.getEntitiesOfClass(Mob.class, worker.getBoundingBox().inflate(12.0))) {
			double distance = mob.distanceToSqr(owner);
			if (distance < nearestDistance) {
				nearest = mob;
				nearestDistance = distance;
			}
		}
		if (nearest == null) {
			if (worker.position().distanceTo(owner.position()) > 4.0) {
				worker.teleportTo(owner.position().x + 2.0, owner.position().y, owner.position().z);
			}
			return;
		}
		if (nearestDistance > 9.0) {
			worker.teleportTo(nearest.position().x, nearest.position().y, nearest.position().z);
		} else {
			worker.attack(nearest);
		}
	}

	private void load() {
		try {
			if (!Files.exists(configPath)) {
				return;
			}
			Config config = GSON.fromJson(Files.readString(configPath), Config.class);
			if (config == null || config.workers == null) {
				return;
			}
			for (Map.Entry<String, String> entry : config.workers.entrySet()) {
				try {
					workers.put(entry.getKey().toLowerCase(Locale.ROOT),
						WorkerMode.valueOf(entry.getValue().toUpperCase(Locale.ROOT)));
				} catch (IllegalArgumentException ignored) {
					workers.put(entry.getKey().toLowerCase(Locale.ROOT), WorkerMode.IDLE);
				}
			}
		} catch (IOException | RuntimeException exception) {
			HelperMod.LOGGER.warn("Could not load HELPER config", exception);
		}
	}

	private void save() {
		try {
			Files.createDirectories(configPath.getParent());
			Config config = new Config();
			config.workers = new ConcurrentHashMap<>();
			for (Map.Entry<String, WorkerMode> entry : workers.entrySet()) {
				config.workers.put(entry.getKey(), entry.getValue().name());
			}
			Files.writeString(configPath, GSON.toJson(config));
		} catch (IOException exception) {
			HelperMod.LOGGER.warn("Could not save HELPER config", exception);
		}
	}

	private static final class Config {
		private Map<String, String> workers;
	}
}
