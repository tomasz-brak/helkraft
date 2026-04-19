# HelKraft
This is a mod inspired by the [gtnh calculator](https://shadowtheage.github.io/gtnh/). Aiming to provide its features directly in game. A huge inspiration for this mod was also [helmod](https://github.com/Helfima/helmod) from factorio.

# Todo:
 - [ ] Support recipies
 - [ ] Gui renderer (MUI2)
 - [ ] Support loops
 - [ ] Allow opening NEI gui in the mod screen.
 - [ ] Data harvesting from NEI(**modify recipie register to contain exact information on speed based on multi build**).

# About the recipie solver:
 - General concept
A recipie is a Bipartite directed hypergraph. With the nodes being either *item* or *fluid* inputs. Or being transformations that take in a set of items and fluids and produce a set of items and fluids.<br>
So it goes as follows:  
```mermaid
graph TD
    A[Item/Fluid] -->|input| B[Transformation]
    B -->|output| C[Item/Fluid]
```
  - Solving the recipie: We use [Tarjan's Strongly Connected Components algorithm](https://en.wikipedia.org/wiki/Tarjan%27s_strongly_connected_components_algorithm) to solve the graph. Finding topological order of the transformations.
 - This approach guarantees that we can solve any recipie, even if it contains loops. **The solver should be able to solve:**
 
 - - [ ] **Simple Recipes**: Handled via standard Topological Sort (after SCCs are identified as singletons).
 - - [ ] **Loops & Priming**: By grouping these into an SCC stops the infinite recursion. Treat the entire SCC as a single "Super-Node" that has a net consumption and a net production.
 - - [ ] recipies with chance outputs (treating the chance as just producing a fraction of the output \[and providing an average\]).
 - - [ ] catalyst items (i.e. item that is required for the transformation but is not consumed in the process, or is recovered later on in the process, even if in other part of the chain can consume the same item as input).

```mermaid
graph TD
%% Base Items
  I0[debug_0: Raw Input]
  I6[debug_6: Coolant / Loop Primer]

%% Transformations (Recipes)
  R1{rec_simple}
  R2{rec_chance}
  R3{rec_catalyst}
  R4{rec_loop_fwd}
  R5{rec_loop_back}

%% Intermediate Items
  I1[debug_1: Dust]
  I2[debug_2: Clean Dust]
  I3[debug_3: Slag Byproduct]
  I4((debug_4: Catalyst))
  I5[debug_5: Hot Alloy]
  I7[debug_7: Hot Coolant]
  I8[debug_8: Final Target]

%% --- Chain Routing ---

%% 1. Simple
  I0 -->|1.0x| R1
  R1 -->|2.0x| I1

%% 2. Chance
  I1 -->|1.0x| R2
  R2 -->|1.0x - 100%| I2
  R2 -.->|1.0x - 20%| I3

%% 3. Catalyst
  I2 -->|1.0x| R3
  I4 -->|1.0x| R3
  R3 -->|1.0x - 100%| I4
  R3 -->|1.0x| I5

%% 4. Loop Forward (Cooling)
  I5 -->|1.0x| R4
  I6 -->|1.0x| R4
  R4 -->|1.0x| I8
  R4 -->|1.0x| I7

%% 5. Loop Backward (Recycling Coolant)
  I7 -->|1.0x| R5
  R5 -->|0.95x - 95% Yield| I6
```
