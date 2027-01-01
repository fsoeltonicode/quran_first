# ADR-0003: Dependency Injection — Manual Constructor Injection First

- **Status:** ACCEPTED FOR ANDROID PROTOTYPE — product-owner approval received 2 January 2027; production acceptance remains conditional on prototype validation
- **Date:** 27 December 2026
- **Decision owner:** Product owner + Android lead
- **Scope:** Dependency construction and lifecycle wiring

## Context

The current delivery plan starts with one Android application Gradle module and a modular-monolith package structure. The first Android prototype is small and its dependency graph should remain explicit and testable. The product has long-lived platform components and ViewModels, but there is no evidence yet that a DI framework is necessary.

The architecture already favors constructor dependencies, repository interfaces and app-owned contracts. Framework choice must not drive the architecture.

## Options considered

| Option | Advantages | Trade-offs / risks | Assessment |
|---|---|---|---|
| Manual constructor injection / composition root | No DI dependency, no generated code/plugin, visible graph, easiest for small app/prototype, easy fake injection in tests | More manual wiring; lifecycle scopes must be deliberately owned; can become verbose as graph grows | Preferred initially |
| Hilt (Dagger) | Official Android guidance; generated graph and compile-time binding validation; standardized Android component/lifecycle scopes; integrates with ViewModel/Service/Activity | KSP/kapt/build plugin and generated code; introduces framework annotations and component lifecycle model | Preferred framework if graph complexity warrants it |
| Koin | Kotlin-first DSL, comparatively concise and flexible scopes; optional Compiler Plugin gives compile-time graph checks | Runtime container/lookup model; compiler plugin compatibility/version coupling; graph may otherwise fail at runtime; less aligned with official Android DI-first guidance than Hilt | Viable alternative, not preferred currently |

## Recommendation

Start the Android feasibility prototype with **manual constructor injection and one explicit composition root**. Create dependencies at the Android application boundary and pass them through constructors/interfaces. Use factories where Android framework construction needs lifecycle-aware object creation.

Do not introduce a global service locator or mutable singleton registry. Do not pass Activity/Context/Resources into domain types or screen ViewModels. Keep platform Context usage inside platform/data adapters and application bootstrap.

Revisit Hilt when one or more evidence-based triggers occur:
- Dependency wiring is duplicated or materially difficult to maintain.
- Several Android entry points (Activity, Service, Receiver, Worker) require shared scoped dependencies.
- The graph spans multiple Gradle modules and manual creation becomes error-prone.
- Build-time graph validation and standardized Android lifecycle scopes justify the build/plugin cost.

If adopted later, Hilt is the first framework to evaluate because it is the official Android-recommended integration and validates graph construction at compile time. Koin remains an alternative if runtime module loading or multiplatform sharing becomes a concrete requirement; neither is needed now.

## Product-owner approval record

**2 January 2027:** The product owner explicitly approved manual constructor injection with one explicit composition root as the Quran First Android prototype baseline. Do not add Hilt, Koin, a global service locator, or mutable singleton registry unless concrete dependency-graph complexity justifies a new ADR and explicit owner approval. Production acceptance remains subject to lifecycle and maintainability validation.

## Consequences

Positive:
- No DI library/plugin in the first prototype.
- Explicit dependencies and easy deterministic tests.
- Avoid premature abstraction.

Costs:
- Composition root and factories must be maintained.
- Object lifecycle/scope is explicit and requires tests; no automatic injection into Android components.

## Validation before ACCEPTED

1. Build dependency graph for the Android feasibility prototype manually.
2. Demonstrate unit tests can pass fakes/stubs through constructors without Android runtime.
3. Test lifecycle ownership for FocusRuntimeCoordinator, repositories and ViewModels.
4. Estimate number of concrete bindings/entry points and maintenance burden after prototype.
5. If triggers above are met, create a follow-up ADR comparing Hilt and Koin against actual graph size and Gradle/Kotlin/KSP compatibility.

## Sources

- Android dependency injection guidance / Hilt: https://developer.android.com/training/dependency-injection/hilt-android
- Android architecture recommendations: https://developer.android.com/topic/architecture/recommendations
- Koin vs Hilt: https://insert-koin.io/docs/intro/koin-vs-hilt/
- Koin concepts and optional compiler safety: https://insert-koin.io/docs/intro/what-is-koin/
- Dagger/Hilt: https://dagger.dev/hilt/
