# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](http://keepachangelog.com/en/1.0.0/)
and this project adheres to [Semantic Versioning](http://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- **Java 11 or later is required** (GraphStream 2.0 runs on Java 8).
- **`Eades84Layout` and `HierarchicalLayout` moved** from
  `org.graphstream.ui.layout` to `org.graphstream.algorithm.layout`: update
  your imports. The package was split between gs-core and gs-algo, which the
  Java module system does not allow (gs-core#362).
- Generators fail fast instead of looping forever on parameters that cannot
  work: `LobsterGenerator` throws `IllegalArgumentException` when
  `maxDegree = 1` or `maxDistance < 1` (gs-core#358), and the
  `BarabasiAlbertGenerator` constructor rejects `maxLinksPerStep < 1`.
- `URLGenerator` decodes pages with the charset declared by the server, and
  UTF-8 otherwise.

### Added

- `Automatic-Module-Name: gs.algo` in the jar manifest, for use with the Java
  module system.

### Fixed

- `TarjanStronglyConnectedComponents` no longer overflows the stack on large
  graphs (it is now iterative).
- All-pairs shortest paths (`APSP`) used the last of parallel edges in
  multigraphs instead of the cheapest one (gs-core#52).
- `RandomGenerator` with an average degree below 1 never ended
  (`RandomTools.binomial()` looped when `n = 0` or `p >= 1`).
- `URLGenerator` could stop reading a page before its end.
- `HierarchicalLayout.clear()` did nothing: the layout kept its nodes
  (gs-core#205).
- `HierarchicalLayout` and `Eades84Layout` computed wrong bounds
  (`getLowPoint()`, `getHiPoint()`): the high point started at
  `Double.MIN_VALUE`, the smallest positive number, so it was never negative;
  `Eades84Layout` also took the high point from the low point.
