# Implementation status — 1.0.0-alpha.1

Implemented:

- Server-authoritative item identity and persistent blade data
- Four-step ground chain, dash cut, draw cut, aerial chain and plunge
- Guard, just guard and projectile reflection
- Summoned sword and delayed multi-slash finisher
- Combat-rank gain and decay from D through SSS
- Soul gauge, kill counter and refinement-aware damage
- PvP disabled by default; NPC/shopkeeper exclusion
- Per-action target and particle budgets
- Thirty-two original 3D katana blade models (18 core + 6 Slimefun mechanical + 4 MonaProjectE alchemy + 4 InfinityExpansion endgame), six themed 3D waist-mounted Saya (sheath) models with `ItemDisplay` hip tracking (`/bladearts sheath`), and six forging materials
- **32 unique original Slash Arts (SA)** and **32 unique original Special Effects (SE)** (1-to-1 dedicated per blade with XP level requirements), five Summoned Sword modes (`Summoned`, `Blistering`, `Heavy Rain`, `Spiral`, `Storm` scaling 6 → 8 at S+ rank), Super SA (1000+ kills, full durability, enchanted, 50% durability cost), Shift Lock-On, Broken blade state + Anvil ProudSoul forging (up to +250 refine & durability growth)
- Mechanical Blade Heat / Overheat / Overdrive HUD (`⚡J | 熱量% | 出力モード`), EMC variable output tiers (`/ba mode` for アルケミア / クラインΩ), and **4 Infinity Unique Mechanics** (`深淵の眼`, `質量蓄積`, `戦術演算コア Matrix Combat OS`, `無限法則選択 8 Laws` + Transcendent Ranks `EX / EX+ / Ω / ∞`)
- Slimefun `Rechargeable` energy integration (Joules) for all Mechanical Blades & `INF_MATRIX` (+20%–25% Overdrive output & zero durability loss when charged)
- MonaProjectE live EMC consumption integration (`ProjectEDatabase.transact`) for all four Alchemy Blades (+25%–30% EMC-amplified damage & zero durability loss with ledger logging)
- Multi-frame 3D slash ribbon animations, interpolated ItemDisplay phantom blades (summoned swords, combo afterimages, orbiting special blades), plunge shockwaves, and just-guard parry rings
- Slimefun nested categories, crafting recipes, 78 custom forging materials with pixel-art textures, 4 Slimefun electric `AContainer` processing machines (`抜刀合金精錬炉`, `耀魂濃縮精製機`, `精密機械刀組立機`, `超圧縮特異点生成機`), Mechanical Blade tier, runtime-detected MonaProjectE alchemy tier (16.5-36 base ATK), and InfinityExpansion endgame tier (40-53 base ATK)
- Optional validated client input channel

Known limitation:

- A Paper server can trigger vanilla arm swings, movement, particles, sounds and model changes, but cannot install arbitrary skeletal full-body animation clips into an unmodified client. The server version reproduces timing and gameplay behavior. A future optional client animation module can consume the validated input/result protocol without becoming authoritative.
