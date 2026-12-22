package local.genesis.core.metadata;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class ResourceRegistryTest {
  record Plain(String name) {}

  @UiResource
  record DefaultName(String name) {}

  @UiResource("customer")
  record Named(String name) {}

  @UiResource(" ")
  record InvalidName(String name) {}

  record Secret(String name, Object secret) {}

  record Unknown(Object value) {}

  record StatusField(TypeInferenceTest.Status status) {}

  record Empty() {}

  interface Unsupported {}

  static PropertyMetadata text(String name, String component) {
    return new PropertyMetadata(name, ValueType.TEXT, component, true, List.of());
  }

  static ResourceMetadata component(ResourceMetadata input, String replacement) {
    return new ResourceMetadata(
        input.id(),
        input.properties().stream().map(property -> property.withComponent(replacement)).toList());
  }

  @Test
  void exposesAnImmutableSortedSnapshotOfExplicitIds() {
    var registry = new ResourceRegistry();
    assertEquals(List.of(), registry.registeredIds());
    registry.register("zeta", Plain.class);
    registry.register("alpha", Plain.class);
    var snapshot = registry.registeredIds();
    assertEquals(List.of("alpha", "zeta"), snapshot);
    assertThrows(UnsupportedOperationException.class, () -> snapshot.clear());
    registry.register("middle", Plain.class);
    assertEquals(List.of("alpha", "zeta"), snapshot);
    assertEquals(List.of("alpha", "middle", "zeta"), registry.registeredIds());
  }

  @Test
  void requiresExplicitRegistrationAndUsesDocumentedIdentifiers() {
    var registry = new ResourceRegistry();
    assertThrows(IllegalArgumentException.class, () -> registry.metadata("customer"));
    assertThrows(IllegalArgumentException.class, () -> registry.metadata("Plain"));
    registry.register(Plain.class);
    registry.register(DefaultName.class);
    registry.register(Named.class);
    registry.register("override", Named.class);
    assertEquals(
        new ResourceMetadata("Plain", List.of(text("name", "text"))), registry.metadata("Plain"));
    assertEquals("DefaultName", registry.metadata("DefaultName").id());
    assertEquals("customer", registry.metadata("customer").id());
    assertEquals("override", registry.metadata("override").id());
    assertThrows(IllegalArgumentException.class, () -> registry.register(InvalidName.class));
    assertThrows(IllegalArgumentException.class, () -> registry.register("customer", Plain.class));
    assertEquals("customer", registry.metadata("customer").id());
    assertThrows(IllegalArgumentException.class, () -> registry.register(Plain.class));
    registry.register("plain", Plain.class);
    assertEquals("plain", registry.metadata("plain").id());
    registry.register("empty", Empty.class);
    assertEquals(new ResourceMetadata("empty", List.of()), registry.metadata("empty"));
  }

  @Test
  void rejectsInvalidRegistrationsAndInputs() {
    var registry = new ResourceRegistry();
    for (var type :
        List.of(
            int.class,
            Unsupported.class,
            String[].class,
            TypeInferenceTest.Status.class,
            UiResource.class)) {
      assertThrows(IllegalArgumentException.class, () -> registry.register("invalid", type));
    }
    assertThrows(NullPointerException.class, () -> registry.register((Class<?>) null));
    assertThrows(NullPointerException.class, () -> registry.register("invalid", null));
    assertThrows(NullPointerException.class, () -> registry.register("invalid", Plain.class, null));
    assertThrows(
        NullPointerException.class,
        () ->
            registry.register("invalid", Plain.class, new HashSet<>(Arrays.asList((String) null))));
    assertThrows(IllegalArgumentException.class, () -> registry.register("", Plain.class));
    assertThrows(
        IllegalArgumentException.class,
        () -> registry.register("invalid", Plain.class, Set.of("bad.path")));
    assertThrows(IllegalArgumentException.class, () -> registry.metadata(" "));
    assertThrows(NullPointerException.class, () -> registry.metadata(null));
    assertThrows(
        NullPointerException.class,
        () -> new ResourceRegistry(null, List.of(), MetadataObserver.none()));
    assertThrows(
        NullPointerException.class,
        () -> new ResourceRegistry(List.of(), null, MetadataObserver.none()));
    assertThrows(
        NullPointerException.class,
        () -> new ResourceRegistry(List.of(), List.of(), (MetadataObserver) null));
    assertThrows(
        NullPointerException.class,
        () ->
            new ResourceRegistry(
                Arrays.asList((MetadataContributor) null), List.of(), MetadataObserver.none()));
    assertThrows(
        NullPointerException.class,
        () ->
            new ResourceRegistry(
                List.of(), Arrays.asList((MetadataConfigurator) null), MetadataObserver.none()));
    registry.register(Plain.class);
    assertThrows(
        NullPointerException.class, () -> registry.contextualMetadata("Plain", null, List.of()));
    assertThrows(
        NullPointerException.class, () -> registry.contextualMetadata("Plain", Map.of(), null));
    assertThrows(
        NullPointerException.class,
        () ->
            registry.contextualMetadata(
                "Plain", Map.of(), Arrays.asList((MetadataConfigurator) null)));
    var badContext = new HashMap<String, String>();
    badContext.put("value", null);
    assertThrows(
        NullPointerException.class,
        () -> registry.contextualMetadata("Plain", badContext, List.of()));
    registry.register("unknownExclusion", Plain.class, Set.of("missing"));
    assertThrows(IllegalArgumentException.class, () -> registry.metadata("unknownExclusion"));
    registry.register("unsupported", Unknown.class);
    assertThrows(IllegalArgumentException.class, () -> registry.metadata("unsupported"));
    registry.register("object", Object.class);
    assertThrows(IllegalArgumentException.class, () -> registry.metadata("object"));
  }

  @Test
  void copiesExclusionsAndNeverPassesExcludedPropertiesToExtensions() {
    var seen = new ArrayList<String>();
    var registry =
        new ResourceRegistry(
            List.of(
                (owner, name, javaType) -> {
                  assertSame(Secret.class, owner);
                  assertSame(String.class, javaType);
                  seen.add(name);
                  return Optional.empty();
                }),
            List.of(
                (metadata, context) -> {
                  assertEquals(Map.of(), context);
                  assertEquals(List.of(text("name", "text")), metadata.properties());
                  assertThrows(
                      UnsupportedOperationException.class, () -> metadata.properties().clear());
                  return metadata;
                }),
            MetadataObserver.none());
    var excluded = new HashSet<>(Set.of("secret"));
    registry.register("safe", Secret.class, excluded);
    excluded.clear();
    assertEquals(List.of(text("name", "text")), registry.metadata("safe").properties());
    assertEquals(List.of("name"), seen);
    var malicious =
        (MetadataConfigurator)
            (input, context) ->
                new ResourceMetadata(
                    input.id(), List.of(text("name", "text"), text("secret", "text")));
    assertThrows(
        IllegalArgumentException.class,
        () -> registry.contextualMetadata("safe", Map.of(), List.of(malicious)));
    assertEquals(List.of(text("name", "text")), registry.metadata("safe").properties());
    registry.register("safeDefault", Secret.class, Set.of("secret"));
    assertEquals("safeDefault", registry.metadata("safeDefault").id());
  }

  @Test
  void supportsContributorFallbackAndOrderedOverridesWithoutMutatingCallerLists() {
    var calls = new ArrayList<String>();
    var contributors = new ArrayList<MetadataContributor>();
    contributors.add(
        (owner, name, type) -> {
          calls.add("skip");
          return Optional.empty();
        });
    contributors.add(
        (owner, name, type) -> {
          assertSame(Unknown.class, owner);
          assertEquals("value", name);
          assertSame(Object.class, type);
          calls.add("resolve");
          return Optional.of(
              new PropertyMetadata(name, ValueType.CUSTOM, "address", true, List.of()));
        });
    contributors.add(
        (owner, name, type) -> {
          throw new AssertionError("Primeiro resultado deve prevalecer.");
        });
    var configurators = new ArrayList<MetadataConfigurator>();
    configurators.add(
        (input, context) -> {
          assertEquals("address", input.properties().getFirst().component());
          return component(input, "first");
        });
    configurators.add(
        (input, context) -> {
          assertEquals("first", input.properties().getFirst().component());
          return component(input, "second");
        });
    var registry = new ResourceRegistry(contributors, configurators, MetadataObserver.none());
    contributors.clear();
    configurators.clear();
    registry.register(Unknown.class);
    var metadata = registry.metadata("Unknown");
    assertEquals(List.of("skip", "resolve"), calls);
    assertEquals(
        new ResourceMetadata(
            "Unknown",
            List.of(new PropertyMetadata("value", ValueType.CUSTOM, "second", true, List.of()))),
        metadata);
    assertSame(metadata, registry.metadata("Unknown"));
    assertEquals(List.of("skip", "resolve"), calls);
  }

  @Test
  void rejectsContributorNullAndRenamedOutputsAndPropagatesFailure() {
    for (MetadataContributor contributor :
        List.<MetadataContributor>of(
            (owner, name, type) -> null,
            (owner, name, type) -> Optional.of(text("renamed", "text")),
            (owner, name, type) -> {
              throw new IllegalStateException("Falha da extensão.");
            })) {
      var registry = new ResourceRegistry(List.of(contributor), List.of(), MetadataObserver.none());
      registry.register(Plain.class);
      assertThrows(RuntimeException.class, () -> registry.metadata("Plain"));
    }
  }

  @Test
  void rejectsInvalidConfiguratorResultsAtEveryBoundary() {
    var failures =
        List.<MetadataConfigurator>of(
            (input, context) -> null,
            (input, context) -> new ResourceMetadata("renamed", input.properties()),
            (input, context) -> new ResourceMetadata(input.id(), List.of(text("unknown", "text"))),
            (input, context) ->
                new ResourceMetadata(
                    input.id(),
                    List.of(
                        new PropertyMetadata(
                            "name", ValueType.INTEGER, "integer", true, List.of()))),
            (input, context) ->
                new ResourceMetadata(
                    input.id(),
                    List.of(
                        new PropertyMetadata("name", ValueType.TEXT, "text", false, List.of()))),
            (input, context) -> {
              throw new IllegalStateException("Falha do configurator.");
            });
    for (var configurator : failures) {
      var registry =
          new ResourceRegistry(List.of(), List.of(configurator), MetadataObserver.none());
      registry.register(Plain.class);
      assertThrows(RuntimeException.class, () -> registry.metadata("Plain"));
      var contextual = new ResourceRegistry();
      contextual.register(Plain.class);
      assertThrows(
          RuntimeException.class,
          () -> contextual.contextualMetadata("Plain", Map.of(), List.of(configurator)));
      assertEquals(List.of(text("name", "text")), contextual.metadata("Plain").properties());
    }
    var registry = new ResourceRegistry();
    registry.register(StatusField.class);
    assertThrows(
        IllegalArgumentException.class,
        () ->
            registry.contextualMetadata(
                "StatusField",
                Map.of(),
                List.of(
                    (input, context) ->
                        new ResourceMetadata(
                            input.id(),
                            List.of(
                                new PropertyMetadata(
                                    "status",
                                    ValueType.ENUM,
                                    "select",
                                    true,
                                    List.of("OTHER")))))));
  }

  @Test
  void makesRemovalMonotonicAcrossStaticAndContextualConfigurators() {
    MetadataConfigurator remove = (input, context) -> new ResourceMetadata(input.id(), List.of());
    MetadataConfigurator restore =
        (input, context) -> new ResourceMetadata(input.id(), List.of(text("name", "text")));
    var registry = new ResourceRegistry(List.of(), List.of(remove), MetadataObserver.none());
    registry.register(Plain.class);
    assertEquals(List.of(), registry.metadata("Plain").properties());
    assertThrows(
        IllegalArgumentException.class,
        () -> registry.contextualMetadata("Plain", Map.of(), List.of(restore)));
    var invalid =
        new ResourceRegistry(List.of(), List.of(remove, restore), MetadataObserver.none());
    invalid.register(Plain.class);
    assertThrows(IllegalArgumentException.class, () -> invalid.metadata("Plain"));
  }

  @Test
  void contextualizesAnImmutableSnapshotWithoutCachingIt() {
    var registry = new ResourceRegistry();
    registry.register(Plain.class);
    var original = registry.metadata("Plain");
    var context = new HashMap<>(Map.of("component", "currency"));
    MetadataConfigurator contextual =
        (input, snapshot) -> {
          assertThrows(
              UnsupportedOperationException.class, () -> snapshot.put("component", "forbidden"));
          context.put("component", "changed");
          return component(input, snapshot.get("component"));
        };
    var extensions = new ArrayList<>(List.of(contextual));
    var result = registry.contextualMetadata("Plain", context, extensions);
    extensions.clear();
    assertEquals("currency", result.properties().getFirst().component());
    assertEquals("changed", context.get("component"));
    assertSame(original, registry.metadata("Plain"));
    assertEquals("text", original.properties().getFirst().component());
    assertEquals(
        "date",
        registry
            .contextualMetadata(
                "Plain",
                Map.of("component", "date"),
                List.of((input, snapshot) -> component(input, snapshot.get("component"))))
            .properties()
            .getFirst()
            .component());
    assertSame(original, registry.contextualMetadata("Plain", Map.of(), List.of()));
  }

  @Test
  void isolatesAliasesAndRegistryInstances() {
    var registry =
        new ResourceRegistry(
            List.of(),
            List.of((input, context) -> component(input, input.id())),
            MetadataObserver.none());
    registry.register("first", Plain.class);
    registry.register("second", Plain.class);
    assertEquals("first", registry.metadata("first").properties().getFirst().component());
    assertEquals("second", registry.metadata("second").properties().getFirst().component());
    var independent = new ResourceRegistry();
    independent.register("first", Secret.class, Set.of("name", "secret"));
    assertEquals(List.of(), independent.metadata("first").properties());
    assertEquals(1, registry.metadata("first").properties().size());
  }

  @Test
  void retriesFailedBuildsWithoutPublishingPartialMetadata() {
    var attempts = new AtomicInteger();
    var failure = new IllegalStateException("Primeira tentativa falha.");
    var registry =
        new ResourceRegistry(
            List.of(),
            List.of(
                (input, context) -> {
                  if (attempts.getAndIncrement() == 0) throw failure;
                  return component(input, "recovered");
                }),
            MetadataObserver.none());
    registry.register(Plain.class);
    assertSame(
        failure, assertThrows(IllegalStateException.class, () -> registry.metadata("Plain")));
    var recovered = registry.metadata("Plain");
    assertEquals("recovered", recovered.properties().getFirst().component());
    assertSame(recovered, registry.metadata("Plain"));
    assertEquals(2, attempts.get());
  }

  @Test
  void publishesOneStaticResultAndIsolatesConcurrentContexts() throws Exception {
    var constructions = new AtomicInteger();
    var registry =
        new ResourceRegistry(
            List.of(
                (owner, name, type) -> {
                  constructions.incrementAndGet();
                  return Optional.empty();
                }),
            List.of(),
            MetadataObserver.none());
    registry.register(Plain.class);
    var start = new CountDownLatch(1);
    try (var executor = Executors.newFixedThreadPool(8)) {
      var results = new ArrayList<Future<ResourceMetadata>>();
      for (int index = 0; index < 16; index++) {
        results.add(
            executor.submit(
                () -> {
                  start.await();
                  return registry.metadata("Plain");
                }));
      }
      start.countDown();
      var shared = results.getFirst().get(10, TimeUnit.SECONDS);
      for (var result : results) assertSame(shared, result.get(10, TimeUnit.SECONDS));
      assertEquals(1, constructions.get());
      var contexts = new ArrayList<Future<ResourceMetadata>>();
      for (int index = 0; index < 16; index++) {
        String component = "tenant-" + index;
        contexts.add(
            executor.submit(
                () ->
                    registry.contextualMetadata(
                        "Plain",
                        Map.of("component", component),
                        List.of((input, context) -> component(input, context.get("component"))))));
      }
      for (int index = 0; index < contexts.size(); index++) {
        assertEquals(
            "tenant-" + index,
            contexts.get(index).get(10, TimeUnit.SECONDS).properties().getFirst().component());
      }
      assertSame(shared, registry.metadata("Plain"));
      assertEquals("text", shared.properties().getFirst().component());
      assertEquals(1, constructions.get());
    }
  }

  @Test
  void rejectsDuplicateIdentifiersAtomically() throws Exception {
    var registry = new ResourceRegistry();
    var start = new CountDownLatch(1);
    var accepted = new AtomicInteger();
    var rejected = new AtomicInteger();
    try (var executor = Executors.newFixedThreadPool(8)) {
      var futures = new ArrayList<Future<?>>();
      for (int index = 0; index < 16; index++) {
        futures.add(
            executor.submit(
                () -> {
                  start.await();
                  try {
                    registry.register("same", Plain.class);
                    accepted.incrementAndGet();
                  } catch (IllegalArgumentException expected) {
                    rejected.incrementAndGet();
                  }
                  return null;
                }));
      }
      start.countDown();
      for (var future : futures) future.get(10, TimeUnit.SECONDS);
    }
    assertEquals(1, accepted.get());
    assertEquals(15, rejected.get());
    assertEquals(
        new ResourceMetadata("same", List.of(text("name", "text"))), registry.metadata("same"));
  }

  @Test
  void observesOperationsWithoutExposingContextAndPreservesFailureOutcomes() {
    var events = new ArrayList<MetadataInstrumentationTest.Event>();
    var clock = new java.util.concurrent.atomic.AtomicLong(100);
    var instrumentation =
        new MetadataInstrumentation(
            (operation, nanos, success) ->
                events.add(new MetadataInstrumentationTest.Event(operation, nanos, success)),
            clock::getAndIncrement);
    var registry = new ResourceRegistry(List.of(), List.of(), instrumentation);
    registry.register("safe", Secret.class, Set.of("secret"));
    registry.metadata("safe");
    registry.metadata("safe");
    registry.contextualMetadata(
        "safe", Map.of("tenant", "sensitive-tenant"), List.of((input, context) -> input));
    assertThrows(IllegalArgumentException.class, () -> registry.metadata("unknown"));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            registry.contextualMetadata(
                "safe",
                Map.of(),
                List.of((input, context) -> new ResourceMetadata("invalid", List.of()))));
    assertEquals(
        1, events.stream().filter(e -> e.operation().equals("genesis.metadata.build")).count());
    assertEquals(
        1, events.stream().filter(e -> e.operation().equals("genesis.metadata.discover")).count());
    assertTrue(
        events.stream()
            .anyMatch(e -> e.operation().equals("genesis.metadata.configure") && !e.successful()));
    assertTrue(
        events.stream()
            .anyMatch(
                e -> e.operation().equals("genesis.metadata.contextualize") && !e.successful()));
    assertTrue(events.stream().allMatch(e -> e.duration() > 0));
    assertFalse(events.toString().contains("sensitive"));
    assertFalse(events.toString().contains("secret"));
    assertFalse(events.toString().contains("safe"));
    assertTrue(
        events.stream()
            .allMatch(
                e ->
                    Set.of(
                            "genesis.metadata.register",
                            "genesis.metadata.lookup",
                            "genesis.metadata.build",
                            "genesis.metadata.discover",
                            "genesis.metadata.contribute",
                            "genesis.metadata.configure",
                            "genesis.metadata.contextualize")
                        .contains(e.operation())));
  }
}
