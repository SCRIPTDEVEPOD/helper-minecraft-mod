package com.example.helper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkerManagerTest {
	@TempDir
	Path tempDirectory;

	@Test
	void startsWithIndependentDefaultWorkers() {
		WorkerManager manager = new WorkerManager(tempDirectory.resolve("helper.json"));

		assertTrue(manager.workerNames().contains("godzillaz"));
		assertTrue(manager.workerNames().contains("rg"));
		assertEquals(WorkerMode.IDLE, manager.modeOf("godzillaz"));
		assertEquals(WorkerMode.IDLE, manager.modeOf("rg"));
	}

	@Test
	void addsRemovesAndChangesWorkerModes() {
		WorkerManager manager = new WorkerManager(tempDirectory.resolve("helper.json"));

		assertTrue(manager.addWorker("test-worker"));
		assertTrue(manager.setMode("test-worker", WorkerMode.GATHER));
		assertEquals(WorkerMode.GATHER, manager.modeOf("TEST-WORKER"));
		assertTrue(manager.removeWorker("test-worker"));
		assertFalse(manager.removeWorker("test-worker"));
	}

	@Test
	void reloadsPersistedModes() {
		Path config = tempDirectory.resolve("helper.json");
		WorkerManager first = new WorkerManager(config);
		assertTrue(first.setMode("rg", WorkerMode.PATROL));

		WorkerManager reloaded = new WorkerManager(config);
		assertEquals(WorkerMode.PATROL, reloaded.modeOf("rg"));
	}
}
