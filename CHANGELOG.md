## [2.4.0](https://github.com/hxreborn/PixelInjector/compare/v2.3.0...v2.4.0) (2027-01-01)

### Features

* **tweak:** add HideVpn ([df0adf6](https://github.com/hxreborn/PixelInjector/commit/df0adf6baede92c85eff4e518a88efca0f4ed7a1))
* **tweak:** add ScreenTimeChip ([d57c1cb](https://github.com/hxreborn/PixelInjector/commit/d57c1cb828de71f806a20034beb4dfe78ffcca07))
* **tweak:** open the player on NowPlayingChip tap ([e2fb0db](https://github.com/hxreborn/PixelInjector/commit/e2fb0dbfd93ed44716675e884f59fa6aea39cefc))
* **ui:** add a dynamic colors switch ([c387263](https://github.com/hxreborn/PixelInjector/commit/c38726321aec2fce3a0bdd29a96accf36705b790)), closes [#147](https://github.com/hxreborn/PixelInjector/issues/147)
* **ui:** group System UI tweaks by category ([061a3e9](https://github.com/hxreborn/PixelInjector/commit/061a3e9eae2c834e9a3a88141a7533bd771a6a9d))

### Bug Fixes

* **tweak:** hide the icon in HideDndIcon on HyperOS ([d5bcc45](https://github.com/hxreborn/PixelInjector/commit/d5bcc452aa60f46638a430c176709075f8127ca4)), closes [#145](https://github.com/hxreborn/PixelInjector/issues/145)
* **tweak:** skip AutoBrightness on HyperOS ([5ccf4ae](https://github.com/hxreborn/PixelInjector/commit/5ccf4aee5ea833fc6508ffab97e86edb888c911f)), closes [#145](https://github.com/hxreborn/PixelInjector/issues/145)
* **tweak:** support Firefox 151 to 158 in FirefoxClassicMenu ([7076f68](https://github.com/hxreborn/PixelInjector/commit/7076f68047647abd9611053e4f63d6464eeb91d0)), closes [#146](https://github.com/hxreborn/PixelInjector/issues/146)
* **ui:** keep slider descriptions in place during a drag ([f320d95](https://github.com/hxreborn/PixelInjector/commit/f320d9534118a4284bfdab06c38f570b1ce6d33c))

### Refactor

* **tweak:** share status bar chip code with NowPlayingChip ([aa1ad18](https://github.com/hxreborn/PixelInjector/commit/aa1ad182cc901d28e3140a9194aa48845515da9f))

## [2.3.0](https://github.com/hxreborn/PixelInjector/compare/v2.2.0...v2.3.0) (2026-12-25)

### Features

* **ui:** add Simplified Chinese translation ([c7f5587](https://github.com/hxreborn/PixelInjector/commit/c7f55873bd99890a3e350920b18e0c94465444d9)), closes [#143](https://github.com/hxreborn/PixelInjector/issues/143)

### Bug Fixes

* **tweak:** explain why FingerprintIcon has no effect on HyperOS ([5586919](https://github.com/hxreborn/PixelInjector/commit/55869197327e1161d19e72f81dab0148c2b3fbde)), closes [#144](https://github.com/hxreborn/PixelInjector/issues/144)
* **tweak:** restore FirefoxClassicMenu on Nightly 164 ([306ad2b](https://github.com/hxreborn/PixelInjector/commit/306ad2becc06e10559c5de6ea9af6c02779dfcea)), closes [#142](https://github.com/hxreborn/PixelInjector/issues/142)
* **tweak:** restore FirefoxMaterialYou on Nightly 164 ([11c9c8d](https://github.com/hxreborn/PixelInjector/commit/11c9c8d81f9eab9776335850c54c61351c296e96)), closes [#141](https://github.com/hxreborn/PixelInjector/issues/141)
* **ui:** translate chip side and fingerprint style labels [skip ci] ([fd38202](https://github.com/hxreborn/PixelInjector/commit/fd3820203dec747755576578bef5d8cc8f0a1863)), closes [#143](https://github.com/hxreborn/PixelInjector/issues/143)

## [2.2.0](https://github.com/hxreborn/PixelInjector/compare/v2.1.1...v2.2.0) (2026-12-23)

### Features

* **tweak:** add a title scroll switch to NowPlayingChip ([ee9ca6a](https://github.com/hxreborn/PixelInjector/commit/ee9ca6a6db27c9033563a0b7165d32fa76ff4d4b)), closes [#140](https://github.com/hxreborn/PixelInjector/issues/140)

### Bug Fixes

* **tweak:** build the HomeMenuEntry icon for DP21 ([ed3356d](https://github.com/hxreborn/PixelInjector/commit/ed3356d32f83f07dcb18c0e5be850e4739a9d6f4)), closes [#139](https://github.com/hxreborn/PixelInjector/issues/139)
* **tweak:** read renamed DP21 request fields in ForceNewTask ([6597d78](https://github.com/hxreborn/PixelInjector/commit/6597d7852a31613a87498f5acb8a1bf77b28ca16)), closes [#139](https://github.com/hxreborn/PixelInjector/issues/139)
* **ui:** show safe mode on tweaks it turned off ([8e7372f](https://github.com/hxreborn/PixelInjector/commit/8e7372fb18b057e4ed652bffe3227ed0001e67e8)), closes [#126](https://github.com/hxreborn/PixelInjector/issues/126) [#127](https://github.com/hxreborn/PixelInjector/issues/127) [#139](https://github.com/hxreborn/PixelInjector/issues/139)

### Performance Improvements

* **ui:** build screen transitions once ([f0cec1e](https://github.com/hxreborn/PixelInjector/commit/f0cec1ed5ce6a234fc8711c47b310386c31bb3ed))
* **ui:** label system sounds once when the sheet opens ([1d05736](https://github.com/hxreborn/PixelInjector/commit/1d0573634f9411158538422e5c13a31c866a3a2a))
* **ui:** open the keyboard without recomposing the dashboard ([7bf21e0](https://github.com/hxreborn/PixelInjector/commit/7bf21e046221d368580326311967f99796024adc))
* **ui:** read the Betterfox list only when it changes ([142432e](https://github.com/hxreborn/PixelInjector/commit/142432eb94cf1a2a5f1d20ae23fdb55101293c87))
* **ui:** share the reload badge shapes across rows ([af9579e](https://github.com/hxreborn/PixelInjector/commit/af9579ec5a8b19fb824accbc3c2173badfdfe997))
* **ui:** show hot reload progress without rebuilding every screen ([3f3adc2](https://github.com/hxreborn/PixelInjector/commit/3f3adc29d7c05d041cda14db0dd4a52f45725124))
* **ui:** sort changelog notes once, not on every scroll ([1b15bd9](https://github.com/hxreborn/PixelInjector/commit/1b15bd9d038797bdf0dd1144b199fac7f9ad6cd7))
* **ui:** stop rebuilding the hue slider gradient while dragging ([86c087f](https://github.com/hxreborn/PixelInjector/commit/86c087f48e8e0582f6fed9289114b6792055711c))
* **ui:** stop rebuilding the top list fade while scrolling ([2e18f03](https://github.com/hxreborn/PixelInjector/commit/2e18f0348729f2d9de6a95beb33f4174296037a9))
* **ui:** stop rebuilding the update card sheen on each update ([4cc68d4](https://github.com/hxreborn/PixelInjector/commit/4cc68d4f9286a2d6b1a4cbcf08afdbb3edd8997d))
* **ui:** trim the report log once per preview ([f22fbc3](https://github.com/hxreborn/PixelInjector/commit/f22fbc3af768370668c889f7a5bf5cf0265c5a07))
* **ui:** update only the Betterfox rows whose state changed ([cf0e537](https://github.com/hxreborn/PixelInjector/commit/cf0e5372fd2f6e9bedaf2d541a7702ad3b681823))
* **ui:** update only the dashboard when its tweaks change ([5f0021f](https://github.com/hxreborn/PixelInjector/commit/5f0021f1be2d1bd63765c8b80aeb6c662effe5e6))

### Dependencies

* **deps:** bump androidx.compose.foundation:foundation ([#135](https://github.com/hxreborn/PixelInjector/issues/135)) [skip ci] ([ebbab33](https://github.com/hxreborn/PixelInjector/commit/ebbab33c6f557e4815ee9bcd74ac00629f096ac8))
* **deps:** bump androidx.compose.foundation:foundation-layout ([#137](https://github.com/hxreborn/PixelInjector/issues/137)) [skip ci] ([bfaff8d](https://github.com/hxreborn/PixelInjector/commit/bfaff8dc64be972a7dbb98d7152e7e16e9530701))
* **deps:** bump androidx.core:core-ktx from 1.19.1 to 1.20.0 ([#138](https://github.com/hxreborn/PixelInjector/issues/138)) [skip ci] ([33820b1](https://github.com/hxreborn/PixelInjector/commit/33820b18d1db3488a125e299377499a77a44a5b8))
* **deps:** bump gradle-wrapper from 9.9.3 to 9.9.4 ([#136](https://github.com/hxreborn/PixelInjector/issues/136)) [skip ci] ([9f451f4](https://github.com/hxreborn/PixelInjector/commit/9f451f4edfc9946ebf1d526276ee9e23595c2458))
* **deps:** bump navigation3 to 1.3.0-alpha07 ([#134](https://github.com/hxreborn/PixelInjector/issues/134)) [skip ci] ([2d05f01](https://github.com/hxreborn/PixelInjector/commit/2d05f017ca755d4cc72a0bad991903bc08e158d0))

## [2.1.1](https://github.com/hxreborn/PixelInjector/compare/v2.1.0...v2.1.1) (2026-12-13)

### Bug Fixes

* **hook:** load libdexkit under an alias path after a hot reload ([caec4a9](https://github.com/hxreborn/PixelInjector/commit/caec4a9f99f2d67f48607c21bbb610a1c4c17da7)), closes [#128](https://github.com/hxreborn/PixelInjector/issues/128) [#129](https://github.com/hxreborn/PixelInjector/issues/129)
* **tweak:** find the inlined PillShot entry on any SystemUI ([79cb814](https://github.com/hxreborn/PixelInjector/commit/79cb8141361b626ea5eb4e931590174be4c5d47e))
* **tweak:** find the ScreenshotSound player callback on any SystemUI ([c73bf82](https://github.com/hxreborn/PixelInjector/commit/c73bf8206118dbdf70468ddb2afe03162f1c712b)), closes [#130](https://github.com/hxreborn/PixelInjector/issues/130)

## [2.1.0](https://github.com/hxreborn/PixelInjector/compare/v2.0.2...v2.1.0) (2026-12-10)

### Features

* **tweak:** add a legacy status bar path to HideDndIcon ([5036b8d](https://github.com/hxreborn/PixelInjector/commit/5036b8d405dc68b7b09fa05df5d450c051da9dbf)), closes [#110](https://github.com/hxreborn/PixelInjector/issues/110)
* **tweak:** add PillTint for a Material You gesture pill ([89005d6](https://github.com/hxreborn/PixelInjector/commit/89005d66804eb28943989028ac64aeb0c5ad002d))

### Bug Fixes

* **hook:** fail hot reload when the saved class loader is missing ([0942125](https://github.com/hxreborn/PixelInjector/commit/09421250617de624f1044a17676562e4fd399533))

### Dependencies

* **deps:** bump androidx.compose:compose-bom ([#120](https://github.com/hxreborn/PixelInjector/issues/120)) ([d7f16a5](https://github.com/hxreborn/PixelInjector/commit/d7f16a5c59e39a0724a68f19f483bb1e47bd73e5))
* **deps:** bump androidx.compose.foundation:foundation ([#122](https://github.com/hxreborn/PixelInjector/issues/122)) ([8f03df8](https://github.com/hxreborn/PixelInjector/commit/8f03df846b27e3eda8b111b93141d126ee5d4055))
* **deps:** bump androidx.compose.foundation:foundation-layout ([#121](https://github.com/hxreborn/PixelInjector/issues/121)) ([e46ba71](https://github.com/hxreborn/PixelInjector/commit/e46ba71150e251b8559cfc0b14532783e7618363))
* **deps:** bump kotlin from 2.4.21 to 2.5.0 ([#118](https://github.com/hxreborn/PixelInjector/issues/118)) ([565e819](https://github.com/hxreborn/PixelInjector/commit/565e819abb99ddd856cd6d70ff1ab75bce8a63fd))
* **deps:** bump navigation3 from 1.3.0-alpha05 to 1.3.0-alpha06 ([#119](https://github.com/hxreborn/PixelInjector/issues/119)) ([8ca0ae7](https://github.com/hxreborn/PixelInjector/commit/8ca0ae7904bdd4c9ae2b3081fb895cd267b42aa1))

## [2.0.2](https://github.com/hxreborn/PixelInjector/compare/v2.0.1...v2.0.2) (2026-12-06)

### Bug Fixes

* **tweak:** crop the CrtScreenOff container with public setCrop ([54d2ca9](https://github.com/hxreborn/PixelInjector/commit/54d2ca9ad318e674aee1fcdc3768d6bc00863a9e)), closes [#116](https://github.com/hxreborn/PixelInjector/issues/116) [#117](https://github.com/hxreborn/PixelInjector/issues/117)
* **tweak:** skip AutoBrightness on a View brightness slider ([ffe5209](https://github.com/hxreborn/PixelInjector/commit/ffe5209e7dbb3f6edd307b299ae8439bc15370f0)), closes [#112](https://github.com/hxreborn/PixelInjector/issues/112)
* **tweak:** skip HideDndIcon below Android 17 ([07397df](https://github.com/hxreborn/PixelInjector/commit/07397dfb1ac6cdd4c8a5c23978b96afaf3643d61)), closes [#114](https://github.com/hxreborn/PixelInjector/issues/114) [#115](https://github.com/hxreborn/PixelInjector/issues/115)
* **tweak:** skip HideDndIcon on a zen view model without an icon ([569db7b](https://github.com/hxreborn/PixelInjector/commit/569db7b86e04b4ecd23a32b586999d98f0edb231)), closes [#110](https://github.com/hxreborn/PixelInjector/issues/110)
* **tweak:** skip TunerIcons below Android 17 ([c045cbf](https://github.com/hxreborn/PixelInjector/commit/c045cbfa6ef22da2d8f315cd97ac4f66b90dc315)), closes [#114](https://github.com/hxreborn/PixelInjector/issues/114) [#115](https://github.com/hxreborn/PixelInjector/issues/115)
* **tweak:** skip TunerIcons on the flow-based status icon list ([34dfb06](https://github.com/hxreborn/PixelInjector/commit/34dfb0659bfe63385e0cb28871e04b93275e69f5)), closes [#110](https://github.com/hxreborn/PixelInjector/issues/110)

### Dependencies

* **deps:** bump Kotlin to 2.5.0, Compose BOM and navigation3 ([c26fc56](https://github.com/hxreborn/PixelInjector/commit/c26fc56fea9d1c9712ddfa880ec4a57616c12e63))

## [2.0.1](https://github.com/hxreborn/PixelInjector/compare/v2.0.0...v2.0.1) (2026-12-02)

### Bug Fixes

* **hook:** build RecomposeTrigger state on a one-argument mutableStateOf ([7189464](https://github.com/hxreborn/PixelInjector/commit/7189464cf2b36afea60a1a80ec49c0d0ea4243ba))
* **tweak:** resolve the AutoBrightness slider and host by shape ([b85c355](https://github.com/hxreborn/PixelInjector/commit/b85c3558baa04b23097ac56a84cb92f5f2c28f1a))
* **tweak:** skip AutoBrightness on a SystemUI without Compose ([79c7d43](https://github.com/hxreborn/PixelInjector/commit/79c7d43d3ed2e2eea7849e1928ee4e2683f8fd16)), closes [#114](https://github.com/hxreborn/PixelInjector/issues/114)
* **tweak:** skip AutoBrightness where SystemUI draws its own button ([9322ae8](https://github.com/hxreborn/PixelInjector/commit/9322ae89932abddcb1d9b49211a12dfbda7bc09c)), closes [#113](https://github.com/hxreborn/PixelInjector/issues/113)

## [2.0.0](https://github.com/hxreborn/PixelInjector/compare/v1.34.0...v2.0.0) (2026-12-01)

### ⚠ BREAKING CHANGES

* **ui:** redesign the dashboard around apps

### Features

* **tweak:** add an auto brightness button beside the QS slider ([f60dfe8](https://github.com/hxreborn/PixelInjector/commit/f60dfe80ffe517fa9f2120aeffad7740ff908aff)), closes [#108](https://github.com/hxreborn/PixelInjector/issues/108)
* **ui:** redesign the dashboard around apps ([248b67b](https://github.com/hxreborn/PixelInjector/commit/248b67b32f979f663d1c08e9c4622f9e661c53d8))

## [1.34.0](https://github.com/hxreborn/PixelInjector/compare/v1.33.1...v1.34.0) (2026-11-30)

### Features

* **reload:** choose between hot reload on toggle and tap to apply ([8f831a1](https://github.com/hxreborn/PixelInjector/commit/8f831a132c612ee9d0b617563ccde2acf957e2b7))
* **reload:** hot reload changed targets after a short idle ([4be1979](https://github.com/hxreborn/PixelInjector/commit/4be19798efdf962b74359da74b9a10dc9b208406))
* **reload:** turn every badge once after a clean hot reload ([41e7ccd](https://github.com/hxreborn/PixelInjector/commit/41e7ccd9f584c1bec982777b1ad6f6cc21bddbaf))
* **report:** settle a result badge on the sent report sheet ([2445fba](https://github.com/hxreborn/PixelInjector/commit/2445fba4ffa249fbb862aad0c7904ad89e9cf6b3))
* **tweak:** add HideDndIcon for the Android 17 status bar ([6b1c0d3](https://github.com/hxreborn/PixelInjector/commit/6b1c0d3a51501427ec999f6f5164f19adaa1d937))
* **tweak:** restore System UI Tuner icon switches on Android 17 ([b26d5cf](https://github.com/hxreborn/PixelInjector/commit/b26d5cf2830217607ce5e026ea940b4ae518a8bd))
* **ui:** fade the top edge of the log and changelog lists ([be23c60](https://github.com/hxreborn/PixelInjector/commit/be23c6060fa4da2b2a2c3a81888528981ddc1b16))
* **ui:** morph the About cookie on tap ([80fb739](https://github.com/hxreborn/PixelInjector/commit/80fb739888a187c506de7f742855caeda54452d0))
* **ui:** pop the tweak symbol on switch on ([1493d2e](https://github.com/hxreborn/PixelInjector/commit/1493d2e921c9f8c6069a49792ef03c866c805d8d))
* **update:** sweep a sheen once across the update card ([c896fa7](https://github.com/hxreborn/PixelInjector/commit/c896fa77b91970c923d27c11810b2ec0ef434a95))

### Bug Fixes

* **tweak:** detect FingerprintIcon Transsion keyguard style renderer ([1be4383](https://github.com/hxreborn/PixelInjector/commit/1be4383e4f8d75b14e11a251b3ff70a29997aba1)), closes [#99](https://github.com/hxreborn/PixelInjector/issues/99)
* **tweak:** keep NowPlayingChip marquee running across playback ticks ([643322f](https://github.com/hxreborn/PixelInjector/commit/643322f43f175f5d5624ce6857b67e142eea8be6)), closes [#107](https://github.com/hxreborn/PixelInjector/issues/107)
* **tweak:** resolve CrtScreenOff display state on Motorola Android 15 ([391b594](https://github.com/hxreborn/PixelInjector/commit/391b594fe51a5d1e9391489d1ca36018d1db72e1)), closes [#103](https://github.com/hxreborn/PixelInjector/issues/103)
* **tweak:** stamp PillShot through ScreenshotData on newer Moto builds ([80185e0](https://github.com/hxreborn/PixelInjector/commit/80185e0d23e03724063c6f450682a2fd6806493a)), closes [#106](https://github.com/hxreborn/PixelInjector/issues/106)
* **tweak:** warn on CrtScreenOff doze misses only when none installs ([5b41f20](https://github.com/hxreborn/PixelInjector/commit/5b41f2083c97b2ef2e2e21685f2e5ee4ccd59cea)), closes [#104](https://github.com/hxreborn/PixelInjector/issues/104)

### Performance Improvements

* **ui:** draw the Betterfox pref flash behind the tile ([7c6c9c0](https://github.com/hxreborn/PixelInjector/commit/7c6c9c0bf2c113330cb56cae6390efaa785005ef))
* **ui:** fade the fingerprint preview circle in a graphics layer ([2b5b9bc](https://github.com/hxreborn/PixelInjector/commit/2b5b9bc5d3e759b07b788f07e111564a61bdb6bf))

### Refactor

* **reload:** extract RunSheet for reload and Betterfox runs ([180e37c](https://github.com/hxreborn/PixelInjector/commit/180e37cb7003dd6af80820a74cb8127ec53fe2f2))
* **reload:** morph the result badge on slowSpatialSpec ([6f15570](https://github.com/hxreborn/PixelInjector/commit/6f1557064eecc4a20d468ef21d1e1600e27912a8))
* **ui:** color the reload count without a graphics layer ([5fd07e5](https://github.com/hxreborn/PixelInjector/commit/5fd07e5add53da4b89c7f97f933e2294d4889fe0))
* **ui:** derive the custom color editor visibility from the pref ([f0aaee7](https://github.com/hxreborn/PixelInjector/commit/f0aaee73024326c03af295ad7de8985eff88a53d))
* **ui:** move the badge polygon morph into PolygonRing ([a1c43c4](https://github.com/hxreborn/PixelInjector/commit/a1c43c464c8b4e0a40bceee04ea45ff905a7f61a))
* **ui:** rename AppIcon.kt to AppGlyph.kt ([8cc5517](https://github.com/hxreborn/PixelInjector/commit/8cc5517f1862cdab98e6def1ffc722dc098eda8c))
* **ui:** share motion scheme transition pairs in Motion.kt ([918f06a](https://github.com/hxreborn/PixelInjector/commit/918f06a9e2b231a958d7df20b51c2698f95b54df))
* **update:** return the sheen as a graphics layer block ([18a7fdc](https://github.com/hxreborn/PixelInjector/commit/18a7fdc8e12f9abe0f7cbf0d6a05d15a9d3130d6))

## [1.33.1](https://github.com/hxreborn/PixelInjector/compare/v1.33.0...v1.33.1) (2026-11-28)

### Bug Fixes

* **build:** update dexkit to 2.3.1 ([df9fe38](https://github.com/hxreborn/PixelInjector/commit/df9fe381cc8d62a57c6696f4c063e1a2b975ee8a))
* **report:** block reports of a home app root sleep failure ([f8ff53a](https://github.com/hxreborn/PixelInjector/commit/f8ff53a278812b9608161d9c8de08cddc8572697)), closes [#102](https://github.com/hxreborn/PixelInjector/issues/102)

### Dependencies

* compile against android api 37.1 ([8526a1e](https://github.com/hxreborn/PixelInjector/commit/8526a1e2364aa5cfa2d6978e682b762794649d42))

## [1.33.0](https://github.com/hxreborn/PixelInjector/compare/v1.32.0...v1.33.0) (2026-11-27)

### Features

* **update:** show the version change and a badge on the update card ([170ee60](https://github.com/hxreborn/PixelInjector/commit/170ee60d92cbd1ef452c55c60181111a4a39202c))

### Bug Fixes

* **report:** skip known fingerprint icon limitations in missing targets ([3b58a46](https://github.com/hxreborn/PixelInjector/commit/3b58a4665c5855e76c78c519cd344254409ef7dc))
* **tweak:** handle HMD Crest Max screenshot and launcher hooks ([2307b59](https://github.com/hxreborn/PixelInjector/commit/2307b596b73cf68c78b08875503b53c36085f594)), closes [#100](https://github.com/hxreborn/PixelInjector/issues/100)
* **tweak:** handle Infinix keyguard events and diagnose the optical icon ([fa757a0](https://github.com/hxreborn/PixelInjector/commit/fa757a0ea2cf08f963e0d1605c556e6d0f13738b))

## [1.32.0](https://github.com/hxreborn/PixelInjector/compare/v1.31.0...v1.32.0) (2026-11-24)

### Features

* **tweak:** scroll long NowPlayingChip titles ([607d05e](https://github.com/hxreborn/PixelInjector/commit/607d05e964d02075e89d6587dcc3b9e7470722df))

### Bug Fixes

* **tweak:** hide NowPlayingChip on the lock screen ([708807f](https://github.com/hxreborn/PixelInjector/commit/708807ff156777b03cac6f77c9cd035b0075f846))
* **tweak:** stop the CrtScreenOff connection during hot reload ([18421f2](https://github.com/hxreborn/PixelInjector/commit/18421f2364bab3994beaa1d0b4b0b4274f927ec8))

### Refactor

* simplify switch tiles and build tooling ([4db4d79](https://github.com/hxreborn/PixelInjector/commit/4db4d791bc436474e1cd0bab3ac02abd8240c486))

## [1.31.0](https://github.com/hxreborn/PixelInjector/compare/v1.30.0...v1.31.0) (2026-11-23)

### Features

* **tweak:** add Google Sans Flex fonts to NowPlayingChip ([a95fb6f](https://github.com/hxreborn/PixelInjector/commit/a95fb6f28771d2a8c50776d9a92fb7bbbcd6d2c8))
* **tweak:** add title fonts to NowPlayingChip ([e6e0ac0](https://github.com/hxreborn/PixelInjector/commit/e6e0ac04331c6f876043c3e8c5524889c6a2495f)), closes [#90](https://github.com/hxreborn/PixelInjector/issues/90)
* **ui:** add color swatches and a live preview to NowPlayingChip ([f430701](https://github.com/hxreborn/PixelInjector/commit/f4307017cee2d7a7796922110db9b9ac0d6f2c9d))
* **ui:** add Reset to default to the NowPlayingChip sheet ([2a943f5](https://github.com/hxreborn/PixelInjector/commit/2a943f57a97f5b18cf8a23e3b9bae489cdd43962))

### Bug Fixes

* **reload:** open the process picker when no target is stale ([30d7b7a](https://github.com/hxreborn/PixelInjector/commit/30d7b7ac29324eac12eaf3d5101d051c2b92b893))
* **tweak:** allow hot reload after a CrtScreenOff screen-off ([96f1242](https://github.com/hxreborn/PixelInjector/commit/96f12426ac261fcce041646d5cae1db1eb6aeac4))
* **tweak:** customize EmptyShade text on One UI 9 ([a9aa3d5](https://github.com/hxreborn/PixelInjector/commit/a9aa3d5776420c02d3f2642059a8c3759eb973b9)), closes [#98](https://github.com/hxreborn/PixelInjector/issues/98)
* **tweak:** fit FirefoxClassicMenu labels on Nightly ([3e4d2df](https://github.com/hxreborn/PixelInjector/commit/3e4d2dfe2fa27dacc32999df9a7be8becdca8e86)), closes [#97](https://github.com/hxreborn/PixelInjector/issues/97)
* **tweak:** remove the shade option from NowPlayingChip ([9fe85c0](https://github.com/hxreborn/PixelInjector/commit/9fe85c0528ec2e32959a94301d1fe2e0eab38c37))
* **tweak:** restore FirefoxClassicMenu on Nightly ([62f1972](https://github.com/hxreborn/PixelInjector/commit/62f1972c20e1c95bf9a602205559a42deaf8fe91)), closes [#97](https://github.com/hxreborn/PixelInjector/issues/97)
* **tweak:** restore FirefoxLoadingIndicator on Nightly ([22fdda9](https://github.com/hxreborn/PixelInjector/commit/22fdda9d2b15c1b30205aac9754c2a15f187f565)), closes [#97](https://github.com/hxreborn/PixelInjector/issues/97)
* **tweak:** restore FirefoxMaterialYou on Nightly ([d4fa341](https://github.com/hxreborn/PixelInjector/commit/d4fa3413fe6b7a4cf671f30c148545c395bb0efa)), closes [#97](https://github.com/hxreborn/PixelInjector/issues/97)
* **tweak:** support CrtScreenOff on One UI 9 ([d55c47f](https://github.com/hxreborn/PixelInjector/commit/d55c47fdba222aa1c5565366ccc513f89056bbac)), closes [#98](https://github.com/hxreborn/PixelInjector/issues/98)
* **ui:** keep Betterfox value labels on one line ([0e10064](https://github.com/hxreborn/PixelInjector/commit/0e10064f3c276a02c57969ada156fa94e4b57386))
* **ui:** pin the NowPlayingChip preview above its settings ([f42ca5d](https://github.com/hxreborn/PixelInjector/commit/f42ca5d77853296803eabe0ad741247e6e104063))

## [1.30.0](https://github.com/hxreborn/PixelInjector/compare/v1.29.1...v1.30.0) (2026-11-21)

### Features

* **update:** add an install action to the update notification ([d520632](https://github.com/hxreborn/PixelInjector/commit/d520632461820b65d9119c278a10e6a9d83fd410))

### Bug Fixes

* **hook:** quarantine a tweak only after two install deaths in a boot ([4f92297](https://github.com/hxreborn/PixelInjector/commit/4f92297ba09f1f336ea6d524b14d008cc4d54ae8))
* **report:** send ROM code without resources.arsc over the size limit ([06ec8f1](https://github.com/hxreborn/PixelInjector/commit/06ec8f106f3fa9e16ef1ff304f159fdbd7932941)), closes [#92](https://github.com/hxreborn/PixelInjector/issues/92)
* **tweak:** add CrtScreenOff support for OxygenOS 16 ([d1408c6](https://github.com/hxreborn/PixelInjector/commit/d1408c6b0f2cf1a55f091cf6dc116b3d07cca965)), closes [#92](https://github.com/hxreborn/PixelInjector/issues/92)
* **tweak:** add FingerprintIcon support for OxygenOS 16 ([3707193](https://github.com/hxreborn/PixelInjector/commit/37071938f184facb6ac920331152466b6096249f)), closes [#92](https://github.com/hxreborn/PixelInjector/issues/92)
* **tweak:** play CrtScreenOff with always-on display ([4f4a1cd](https://github.com/hxreborn/PixelInjector/commit/4f4a1cd87b893f489fa0dd5ad529b8fdaf7a1a63)), closes [#93](https://github.com/hxreborn/PixelInjector/issues/93)

## [1.29.1](https://github.com/hxreborn/PixelInjector/compare/v1.29.0...v1.29.1) (2026-11-21)

### Bug Fixes

* **ui:** draw the notification icon at full size ([59a9609](https://github.com/hxreborn/PixelInjector/commit/59a9609ee1b292c8caaba8291a9255a15741f8fd))

## [1.29.0](https://github.com/hxreborn/PixelInjector/compare/v1.28.2...v1.29.0) (2026-11-21)

### Features

* **update:** add update and later actions to the update notification ([28f70a2](https://github.com/hxreborn/PixelInjector/commit/28f70a226ec002b9c1f8372c7e3722d4b5b653ba))

### Bug Fixes

* **log:** name the exception in companion log reasons ([f7fc49e](https://github.com/hxreborn/PixelInjector/commit/f7fc49eb3339da711756880bf43e9d6c3dd85015))
* **log:** name the exception when a log reason has no message ([c60f494](https://github.com/hxreborn/PixelInjector/commit/c60f4941091c5a959caf4b35e687578b4c3a92b0))
* **log:** treat a literal null exception message as missing ([f922e9f](https://github.com/hxreborn/PixelInjector/commit/f922e9f803189c7784f8839056b469f3200b7f46))
* **update:** dismiss only the notified version on update ([51d2377](https://github.com/hxreborn/PixelInjector/commit/51d2377e0d86f156674e6af1fbed68a33ea43b6d))
* **update:** keep the newest postponed version and close on update ([e5e1024](https://github.com/hxreborn/PixelInjector/commit/e5e102437f8fd6b524a701adff522045339da4e7))
* **update:** show only the version in the update notification ([2adc965](https://github.com/hxreborn/PixelInjector/commit/2adc965296a4c616dac1d23a9cd89d3aaa334735))

## [1.28.2](https://github.com/hxreborn/PixelInjector/compare/v1.28.1...v1.28.2) (2026-11-20)

### Bug Fixes

* **log:** drop empty and null fields from module log lines ([c7793c6](https://github.com/hxreborn/PixelInjector/commit/c7793c647a013e640b5db116878ebe8dea4efc51))

## [1.28.1](https://github.com/hxreborn/PixelInjector/compare/v1.28.0...v1.28.1) (2026-11-20)

### Bug Fixes

* **update:** hand verified updates to the system installer ([17c5aed](https://github.com/hxreborn/PixelInjector/commit/17c5aed6ffd1d626d82137df0cdf1bf2af59d71d))

## [1.28.0](https://github.com/hxreborn/PixelInjector/compare/v1.27.1...v1.28.0) (2026-11-20)

### Features

* **update:** install updates through the system installer ([8ec9407](https://github.com/hxreborn/PixelInjector/commit/8ec94079f11061248df9fa797e9054139d32dab7))

### Bug Fixes

* **report:** mark safe-mode skipped tweaks as skip instead of miss ([799e291](https://github.com/hxreborn/PixelInjector/commit/799e291856f09be11b3bdc808470ffec709281b1))
* **tweak:** log FingerprintIcon miss when keyguard shows no icon view ([b21e145](https://github.com/hxreborn/PixelInjector/commit/b21e145d3dbab04e4e1ef3f9de70df996c39b55c))

### Dependencies

* **deps:** bump org.jetbrains.kotlinx:kotlinx-serialization-core ([9b6e3ef](https://github.com/hxreborn/PixelInjector/commit/9b6e3ef8ce16430ba4ceec96cb2a83b7fa8b0d1c))

## [1.27.1](https://github.com/hxreborn/PixelInjector/compare/v1.27.0...v1.27.1) (2026-11-20)

### Bug Fixes

* **report:** preserve install diagnostics across log rotation ([72671a1](https://github.com/hxreborn/PixelInjector/commit/72671a12b611c76afc56140266d0221efcc86dfa))
* **report:** retain hook failures and attach ROM code ([2090648](https://github.com/hxreborn/PixelInjector/commit/2090648cfd2d6ca84020994dab79957c9ffd36a9))
* **tweak:** log NowPlayingChip playback transitions ([faab5b9](https://github.com/hxreborn/PixelInjector/commit/faab5b9d36197a58b2ab747e7da065e7ef5803c5))

## [1.27.0](https://github.com/hxreborn/PixelInjector/compare/v1.26.0...v1.27.0) (2026-11-20)

### Features

* **tweak:** add CrtScreenOff screen-off animation ([e69e1c5](https://github.com/hxreborn/PixelInjector/commit/e69e1c571d4b46c9dc4265a24d44eb3c45e5b8b1))
* **ui:** add categorized changelog icons ([34d7d40](https://github.com/hxreborn/PixelInjector/commit/34d7d40523ee03dfba59728528f00ca0824059cd))
* **ui:** add contributors to About ([7702cbd](https://github.com/hxreborn/PixelInjector/commit/7702cbd0c53cbb920ef0bead5daeff8d44185099))
* **ui:** add system font setting ([0f5e95f](https://github.com/hxreborn/PixelInjector/commit/0f5e95fed24d2d7e29fd8c2d0b7a6500a73a4296))

### Bug Fixes

* **hook:** prevent launcher double-tap keyguard flash ([ed0ba00](https://github.com/hxreborn/PixelInjector/commit/ed0ba004fe0694802588abab7cb9020479ec00da))
* **reload:** wait for automatic reload before update notice ([fb6be1f](https://github.com/hxreborn/PixelInjector/commit/fb6be1fa5cba1c9e250e6587b8f050f7d5c80503))
* **service:** keep current service when a replaced one dies ([fe481b3](https://github.com/hxreborn/PixelInjector/commit/fe481b3d3655a96f9a0a1cca69844e4fa39a8056))

### Refactor

* simplify release notes, fonts and contributor snapshots ([78e35ed](https://github.com/hxreborn/PixelInjector/commit/78e35edcd8f13380b95ae3f1d3178621f993c8d8))

### Dependencies

* **deps:** bump gradle-wrapper from 9.9.0 to 9.9.1 ([d3a3f76](https://github.com/hxreborn/PixelInjector/commit/d3a3f768a5b14e909f65fde30dc9fbb06ad2c614))

## [1.26.0](https://github.com/hxreborn/PixelInjector/compare/v1.25.2...v1.26.0) (2026-11-18)

### Features

* **tweak:** add FingerprintIcon wallpaper accent tint ([87222c9](https://github.com/hxreborn/PixelInjector/commit/87222c946eecb85e8720e0c1a0c9a0564e8dd13a)), closes [#73](https://github.com/hxreborn/PixelInjector/issues/73)
* **tweak:** add NowPlayingChip text color, chip color and opacity ([72fcc3a](https://github.com/hxreborn/PixelInjector/commit/72fcc3a3944252cc25311a4014b2dfdb7c860945)), closes [#71](https://github.com/hxreborn/PixelInjector/issues/71)

### Bug Fixes

* **hook:** drop path literals and boot_id read from CrashGuard ([854c007](https://github.com/hxreborn/PixelInjector/commit/854c0079967a04a1109ab82221df611778848923))
* **update:** copy release link when no browser opens it ([47a5a9d](https://github.com/hxreborn/PixelInjector/commit/47a5a9d845a3dc65852641777ee4c755a1ab3249))
* **update:** delete leftover update APK on start ([e5cb9a6](https://github.com/hxreborn/PixelInjector/commit/e5cb9a690b92fb07dc591ce57c1194a66d0d3c67))
* **update:** remove in-app install, open release page in browser ([73a1683](https://github.com/hxreborn/PixelInjector/commit/73a1683b8ff5b22924d157d49013d0a17b1250b7))

### Refactor

* **update:** merge support state flows into one combine ([21714bb](https://github.com/hxreborn/PixelInjector/commit/21714bb0439929c040abd13ae7d97f0f59cfd9da))

## [1.25.2](https://github.com/hxreborn/PixelInjector/compare/v1.25.1...v1.25.2) (2026-11-17)

### Bug Fixes

* **tweak:** stop flagging working BiometricBypass as missing ([39a3da6](https://github.com/hxreborn/PixelInjector/commit/39a3da6bb0bf7cc97fd9afd34e566c969ff8cd48)), closes [#72](https://github.com/hxreborn/PixelInjector/issues/72)

## [1.25.1](https://github.com/hxreborn/PixelInjector/compare/v1.25.0...v1.25.1) (2026-11-15)

### Bug Fixes

* **hook:** update DexKit for shared DEX containers ([cf05bed](https://github.com/hxreborn/PixelInjector/commit/cf05bedf05645f99fe4917f03dc1d1e2bcbbc533))
* **tweak:** remove lock screen switch from NowPlayingChip ([1f5a391](https://github.com/hxreborn/PixelInjector/commit/1f5a391eba0ff0f5e7803c860a17895cb5704644))

## [1.25.0](https://github.com/hxreborn/PixelInjector/compare/v1.24.4...v1.25.0) (2026-11-15)

### Features

* **hook:** quarantine tweaks that crash their host process ([34efb2f](https://github.com/hxreborn/PixelInjector/commit/34efb2fe07ad104b7160c42a434af85e71e97b5e))
* **tweak:** add NowPlayingChip status bar chip ([ef1552a](https://github.com/hxreborn/PixelInjector/commit/ef1552a3932ea042d760777e06e7ce71522f72dd)), closes [#63](https://github.com/hxreborn/PixelInjector/issues/63)
* **ui:** add Indonesian translation ([b77c876](https://github.com/hxreborn/PixelInjector/commit/b77c876eac631e47998e3ed0fbc2183edd9da0ea))

### Bug Fixes

* **hook:** catch Exception and LinkageError instead of Throwable ([bb8a154](https://github.com/hxreborn/PixelInjector/commit/bb8a154d5cbe7a39568d9fb7c08e3396b8769a0c))
* **hook:** scan DexKit from APK files instead of loaded dex memory ([9531994](https://github.com/hxreborn/PixelInjector/commit/95319944287fac08bbd7bb57fa5e7a20bb42d2bd)), closes [#65](https://github.com/hxreborn/PixelInjector/issues/65)
* **hook:** serialize sleep and biometric sound workers ([4fc7e2a](https://github.com/hxreborn/PixelInjector/commit/4fc7e2a39c27ed7b914b3d6d7b9505a9b6693524))
* **tweak:** add Motorola screenshot and heads-up targets ([8276b57](https://github.com/hxreborn/PixelInjector/commit/8276b576822c66bd71d26e0bf4c46059073a4abf)), closes [#55](https://github.com/hxreborn/PixelInjector/issues/55)
* **tweak:** add Transsion screenshot and heads-up targets ([d763cbc](https://github.com/hxreborn/PixelInjector/commit/d763cbce27420e6c9bd40017e47a9d9acf4778a4)), closes [#66](https://github.com/hxreborn/PixelInjector/issues/66)
* **tweak:** bound FingerprintIcon custom image decoding ([ebabeb0](https://github.com/hxreborn/PixelInjector/commit/ebabeb05e8b0e8a1642b17ea6856e1a6a35d6ca9))
* **tweak:** cap ForceNewTask rule input ([7176227](https://github.com/hxreborn/PixelInjector/commit/717622749973df49a86724fcce4ff858bec2b235))
* **tweak:** guard HideShortcutCircles view callbacks ([8e98898](https://github.com/hxreborn/PixelInjector/commit/8e98898f3b2f901c269be6e916011e97ce36929d))
* **tweak:** remove FirefoxClassicMenu pre-draw listeners ([cb2acea](https://github.com/hxreborn/PixelInjector/commit/cb2aceadffa04f71664fc32de0c778171741ec81))
* **tweak:** resolve DownloadChip listener by name before DexKit ([98fed79](https://github.com/hxreborn/PixelInjector/commit/98fed797bc1ca619b96537ba6fe027cc2476cdd1))
* **tweak:** show charging details below wrapped Pixel text ([cd09043](https://github.com/hxreborn/PixelInjector/commit/cd09043a6fc1f4e99ccdcaec2df46e0078992d12)), closes [#62](https://github.com/hxreborn/PixelInjector/issues/62)
* **tweak:** validate BiometricBypass and EmptyShade signatures ([8526a9e](https://github.com/hxreborn/PixelInjector/commit/8526a9e610f70818c01a64decb65804cedcc46c4))

## [1.24.4](https://github.com/hxreborn/PixelInjector/compare/v1.24.3...v1.24.4) (2026-11-09)

### Bug Fixes

* **tweak:** add ChargingDetails support for One UI 8 ([54d7eb9](https://github.com/hxreborn/PixelInjector/commit/54d7eb9e403a3d4bb313269292b3d39e44e8cbc3))
* **tweak:** add DownloadChip tint support for One UI 8 ([d0a2426](https://github.com/hxreborn/PixelInjector/commit/d0a2426c3aa089792014b6e1c99d32e9bcab634d))
* **tweak:** add HideShortcutCircles support for One UI 8 ([fa83025](https://github.com/hxreborn/PixelInjector/commit/fa830257b82a10dcac33d9382dc13cf0567c34a9))
* **tweak:** add PillShot support for One UI 8 ([e02f70d](https://github.com/hxreborn/PixelInjector/commit/e02f70ddd9056cdd41f07c94b2201ad893555189))
* **tweak:** add ScreenshotSound support for One UI 8 ([7114b77](https://github.com/hxreborn/PixelInjector/commit/7114b7728d4b61b298a1b231b06c7713ddd71e5b))
* **tweak:** back up FirefoxBetterfox profiles inside the browser ([e11c9c3](https://github.com/hxreborn/PixelInjector/commit/e11c9c31ed356d66415a005d4adef02fbedca754))
* **tweak:** exclude security prefs from the FirefoxBetterfox list ([349fe7e](https://github.com/hxreborn/PixelInjector/commit/349fe7e0414e388e9a13bc2401162f1f1cbb3c6c))
* **tweak:** report FingerprintIcon unavailable on One UI ([8d5ae55](https://github.com/hxreborn/PixelInjector/commit/8d5ae559c059219556e9c44e7fa0e5d0a65d4b20))
* **ui:** run test intent commands against the opened browser ([894b1f9](https://github.com/hxreborn/PixelInjector/commit/894b1f903a414fc8fe0c8888391b4425f9c112bf))

### Dependencies

* **deps:** bump androidx.compose.material3:material3 ([ce986d7](https://github.com/hxreborn/PixelInjector/commit/ce986d7e06092dca22d6283f457f04c1066339eb))
* **deps:** bump com.android.application from 9.4.1 to 9.5.0 ([3f49541](https://github.com/hxreborn/PixelInjector/commit/3f49541f22a538a1b6788e6d434b2144e3964608))
* **deps:** bump com.android.application from 9.5.0 to 9.5.1 ([449a8df](https://github.com/hxreborn/PixelInjector/commit/449a8df9d814768135c57cae550f9d4041c537a4))
* **deps:** update Android libraries and Gradle ([8b0f2d7](https://github.com/hxreborn/PixelInjector/commit/8b0f2d71142e0ef56403de2432e7bd2dd32672a3))

## [1.24.3](https://github.com/hxreborn/PixelInjector/compare/v1.24.2...v1.24.3) (2026-11-06)

### Bug Fixes

* **report:** link HeadsUpDuration and DownloadChip fixes ([1c28f66](https://github.com/hxreborn/PixelInjector/commit/1c28f66d21c6e6055baf09ffa7a65f8e51625e5b)), closes [#51](https://github.com/hxreborn/PixelInjector/issues/51) [#52](https://github.com/hxreborn/PixelInjector/issues/52)

## [1.24.2](https://github.com/hxreborn/PixelInjector/compare/v1.24.1...v1.24.2) (2026-11-06)

### Bug Fixes

* **tweak:** restore HeadsUpDuration on Android 15 ([0a79285](https://github.com/hxreborn/PixelInjector/commit/0a79285c9d2400d7915b08b59e75cbb14122e08d))
* **tweak:** support DownloadChip on custom ROMs ([a6d6eac](https://github.com/hxreborn/PixelInjector/commit/a6d6eac80c0b77676b13f00e536dcd8e12a7bd69))

## [1.24.1](https://github.com/hxreborn/PixelInjector/compare/v1.24.0...v1.24.1) (2026-11-02)

### Bug Fixes

* **tweak:** catch Exception and LinkageError in HideShortcutCircles ([d8d23e2](https://github.com/hxreborn/PixelInjector/commit/d8d23e2c4a914b81732df78f974584b4bca636cc))
* **tweak:** name the searched members in HideShortcutCircles errors ([128ee02](https://github.com/hxreborn/PixelInjector/commit/128ee029bfe64865b394ebb84103559535c3722c))

## [1.24.0](https://github.com/hxreborn/PixelInjector/compare/v1.23.0...v1.24.0) (2026-11-02)

### Features

* **tweak:** add HideShortcutCircles for lock screen shortcuts ([06cf694](https://github.com/hxreborn/PixelInjector/commit/06cf69443c9239cff850839f01e6e5de78844f8e)), closes [#50](https://github.com/hxreborn/PixelInjector/issues/50)

### Refactor

* **hook:** share RecomposeTrigger and proceedReplacing ([e3ba201](https://github.com/hxreborn/PixelInjector/commit/e3ba201fc5c9df712cbad8d336ab7af974b58842))

## [1.23.0](https://github.com/hxreborn/PixelInjector/compare/v1.22.1...v1.23.0) (2026-10-31)

### Features

* **tweak:** remove the Help us improve notification in DialerDechip ([d2efd80](https://github.com/hxreborn/PixelInjector/commit/d2efd809faf0fc93a7a9ebb472bd8dd037ea6ce6))

## [1.22.1](https://github.com/hxreborn/PixelInjector/compare/v1.22.0...v1.22.1) (2026-10-31)

### Bug Fixes

* **tweak:** call FingerprintIcon getIconState on the live view ([2218eef](https://github.com/hxreborn/PixelInjector/commit/2218eef81e7c189bc4003ed357f0f909c0c3f355)), closes [#47](https://github.com/hxreborn/PixelInjector/issues/47)
* **tweak:** resolve TaskbarHandle without mIsRegionDark on Android 14 ([be809c9](https://github.com/hxreborn/PixelInjector/commit/be809c99c1062c9ea08edf8558358c0f62822aff))

## [1.22.0](https://github.com/hxreborn/PixelInjector/compare/v1.21.0...v1.22.0) (2026-10-29)

### Features

* **tweak:** add support for IronFox in Firefox tweaks ([4427f09](https://github.com/hxreborn/PixelInjector/commit/4427f09a458711fbb04ef53ab92623807338f94d)), closes [#46](https://github.com/hxreborn/PixelInjector/issues/46)

### Bug Fixes

* **hook:** log install skips for processes without tweaks at debug ([a145982](https://github.com/hxreborn/PixelInjector/commit/a14598289cbfe7ad6e8a04e48f1bcff3827d5bdf))
* **reload:** hide processes without tweaks from hot reload ([77a5cf0](https://github.com/hxreborn/PixelInjector/commit/77a5cf04daf6774470e65351f3b9e30ee0b2419d))
* **tweak:** stop FirefoxClassicMenu crashing Iceraven 2.52.0 ([99a04c4](https://github.com/hxreborn/PixelInjector/commit/99a04c45de5637157312db34b4984e42fb3be571))
* **tweak:** strip DialerDechip chips from the Compose call log model ([916aebc](https://github.com/hxreborn/PixelInjector/commit/916aebce158ad1de2c0ece59e930cd1cec045486))

### Performance Improvements

* **log:** recompose only the subtitle while the module log scrolls ([c2d81a8](https://github.com/hxreborn/PixelInjector/commit/c2d81a8c51c66d4b493a7be69d4bb55f107eb493))

## [1.21.0](https://github.com/hxreborn/PixelInjector/compare/v1.20.0...v1.21.0) (2026-10-27)

### Features

* **tweak:** add FirefoxBetterfox with per pref sources and backups ([ca3aea3](https://github.com/hxreborn/PixelInjector/commit/ca3aea3ff7d8bdd0073f1da055c84d1dd9d3582a))
* **tweak:** add FirefoxClassicMenu popup menu for Iceraven and Firefox ([fc07da6](https://github.com/hxreborn/PixelInjector/commit/fc07da629fa5349a989c7780e4a4ecdfc713489a))
* **tweak:** apply Firefox tweak toggles without restarting the browser ([c24ce1f](https://github.com/hxreborn/PixelInjector/commit/c24ce1f415e5a4a85e61b31c87562d5f93187da4))
* **tweak:** set Firefox tweaks per browser with one section each ([29eea7a](https://github.com/hxreborn/PixelInjector/commit/29eea7af776152fb2e3f1326fb40d44acfe8531f))

### Bug Fixes

* **tweak:** keep FirefoxMaterialYou pure black only in the OLED palette ([e5d22f7](https://github.com/hxreborn/PixelInjector/commit/e5d22f74006fac232fdb1c3f04ed63290bb5f26a))
* **tweak:** map FirefoxMaterialYou tertiary roles to wallpaper primary ([3c3b704](https://github.com/hxreborn/PixelInjector/commit/3c3b70417847d039c3cd8222025a1333842ca71f))
* **tweak:** recolor FirefoxMaterialYou through a declared overlayable ([e0d4c8f](https://github.com/hxreborn/PixelInjector/commit/e0d4c8fefcc4b95de8acb032dfa97e463341d2e4))

## [1.20.0](https://github.com/hxreborn/PixelInjector/compare/v1.19.0...v1.20.0) (2026-10-25)

### Features

* **tweak:** add FirefoxLoadingIndicator for Iceraven ([070a66e](https://github.com/hxreborn/PixelInjector/commit/070a66e04919733634e15879f69b39caec8795a3))

### Bug Fixes

* **hook:** let hook failures propagate past tweak install catches ([d6a7fc5](https://github.com/hxreborn/PixelInjector/commit/d6a7fc5de00477c66e0f0ee6d970bc35b15d9578))

### Dependencies

* **deps:** bump aboutlibraries from 15.2.0 to 15.3.0 ([77bb115](https://github.com/hxreborn/PixelInjector/commit/77bb115537fffead2aa58f2316ee7f032b62f904))
* **deps:** bump androidx.compose.material3:material3 ([4996bdb](https://github.com/hxreborn/PixelInjector/commit/4996bdb52efa1eb42ba69f53fc3bb35758a2d82f))
* **deps:** bump gradle-wrapper from 9.8.1 to 9.8.2 ([73d42b1](https://github.com/hxreborn/PixelInjector/commit/73d42b1aeb3c912698e6e807de3bf5c4d7159a97))
* **deps:** bump org.jetbrains.kotlinx:kotlinx-serialization-core ([5abfc48](https://github.com/hxreborn/PixelInjector/commit/5abfc488a4d3be3851bae134aa5706c045dce757))

## [1.19.0](https://github.com/hxreborn/PixelInjector/compare/v1.18.0...v1.19.0) (2026-10-24)

### Features

* **report:** require root to send a report ([3df7e92](https://github.com/hxreborn/PixelInjector/commit/3df7e92950724300f38190b240fa7d5694b89132))
* **report:** show a notice when the module is not loaded ([6c3a4c9](https://github.com/hxreborn/PixelInjector/commit/6c3a4c90de02f76147d92a31446158b6956e13e0))

## [1.18.0](https://github.com/hxreborn/PixelInjector/compare/v1.17.0...v1.18.0) (2026-10-22)

### Features

* **tweak:** add FirefoxMaterialYou for Iceraven and Firefox ([#39](https://github.com/hxreborn/PixelInjector/issues/39)) ([871664a](https://github.com/hxreborn/PixelInjector/commit/871664a9079566eb95e74a00123abc8e0c122a62))

## [1.17.0](https://github.com/hxreborn/PixelInjector/compare/v1.16.0...v1.17.0) (2026-10-21)

### Features

* **update:** group changelog notes by type with area chips ([299abc3](https://github.com/hxreborn/PixelInjector/commit/299abc36df4f62077bf935bfb65a8ab13ace2ab5))

### Bug Fixes

* **tweak:** draw FingerprintIcon on the Android 14 UDFPS keyguard view ([50acb3c](https://github.com/hxreborn/PixelInjector/commit/50acb3cf464ce2073c25fa3abcb17a99c1d6c076)), closes [#38](https://github.com/hxreborn/PixelInjector/issues/38)

## [1.16.0](https://github.com/hxreborn/PixelInjector/compare/v1.15.0...v1.16.0) (2026-10-20)

### Features

* **ui:** animate the update check action swap in settings ([fdbf0d3](https://github.com/hxreborn/PixelInjector/commit/fdbf0d350d3f2ce2e470ce868f3bdbae79613fd5))
* **ui:** confirm or reject the manual update check with haptics ([629579b](https://github.com/hxreborn/PixelInjector/commit/629579bb884cbb3475721a8263687d64e765d155))
* **ui:** morph the reload result badge between cookie and sunny ([1b841f1](https://github.com/hxreborn/PixelInjector/commit/1b841f1b77f3e013a2b4c6bb99f180dd6cbb84f5))
* **ui:** morph the remaining buttons on press ([613e31f](https://github.com/hxreborn/PixelInjector/commit/613e31fe2ef4c57377334d25d64adbc4ced5beb4))
* **ui:** pick download chip options with a connected button group ([233e1c4](https://github.com/hxreborn/PixelInjector/commit/233e1c4826b755a20bbdc63f1e75ddfc15d64921))
* **ui:** resize the reload result chip as its status swaps ([3244224](https://github.com/hxreborn/PixelInjector/commit/324422422300bf929a0a3abe628a12006a68846f))
* **ui:** tick haptics when switching the app filter mode ([ecdedec](https://github.com/hxreborn/PixelInjector/commit/ecdedec914db775bb85fe9cbb07e341846d7ee25))

### Bug Fixes

* **ui:** keep the report delete confirmation across recreation ([2cc0dc8](https://github.com/hxreborn/PixelInjector/commit/2cc0dc87621bac9529e7eae002871e6bace0bfbe))

### Performance Improvements

* **ui:** draw the download chip preview progress without recomposing ([d260694](https://github.com/hxreborn/PixelInjector/commit/d260694451f2b588ddd1f25a111302590fc74cc8))

## [1.15.0](https://github.com/hxreborn/PixelInjector/compare/v1.14.0...v1.15.0) (2026-10-20)

### Features

* **ui:** open the github issue template chooser from about ([b1d0cb8](https://github.com/hxreborn/PixelInjector/commit/b1d0cb83b5ea0233e15501f0560cd0bbfd6c9cbf))

### Bug Fixes

* **ui:** separate changelog releases with cards instead of dividers ([f16af42](https://github.com/hxreborn/PixelInjector/commit/f16af4292f17f452aa98a573c0f3e33ce753b8e9))

## [1.14.0](https://github.com/hxreborn/PixelInjector/compare/v1.13.1...v1.14.0) (2026-10-20)

### Features

* **tweak:** add ten FingerprintIcon icons from crDroid and AospExtended ([80982aa](https://github.com/hxreborn/PixelInjector/commit/80982aad03c5f9c5f72216e0315fa2b2a1bfc7b0))

## [1.13.1](https://github.com/hxreborn/PixelInjector/compare/v1.13.0...v1.13.1) (2026-10-20)

### Bug Fixes

* **tweak:** draw FingerprintIcon picker icons on a lock screen backdrop ([5601896](https://github.com/hxreborn/PixelInjector/commit/5601896b48f9812fabf28d538c5604966a75d1bb))

## [1.13.0](https://github.com/hxreborn/PixelInjector/compare/v1.12.0...v1.13.0) (2026-10-20)

### Features

* **update:** group changelog notes by area with commit links ([13d5f9b](https://github.com/hxreborn/PixelInjector/commit/13d5f9b94676f3e11f1ef0289e35618316e64509))

### Bug Fixes

* **tweak:** find any EmptyShade view collector and carry it on reload ([0654408](https://github.com/hxreborn/PixelInjector/commit/065440884e0ffa5c267c5de37a0c12d6de911ebe))
* **tweak:** find the ScreenshotSound lambda by its log string ([f3300b4](https://github.com/hxreborn/PixelInjector/commit/f3300b47841f975ea0f31446c11e954a9a7d8d2a))
* **tweak:** install HomeMenuEntry on LineageOS 24 and AOSP launchers ([4e813d0](https://github.com/hxreborn/PixelInjector/commit/4e813d0523d2cf7216cee24b63d39a3d37a7d398))
* **tweak:** prefer the exact BiometricBypass onDialogAnimatedIn name ([2aa7f6f](https://github.com/hxreborn/PixelInjector/commit/2aa7f6fe10f1fb9073908184e338d4b8b4ea5747))
* **tweak:** resolve DownloadChip heads-up methods at any arity ([d15464c](https://github.com/hxreborn/PixelInjector/commit/d15464c3e01024b71858776a54e32aed818ed909))
* **tweak:** resolve PillShot captureDisplay at any arity ([82f90ad](https://github.com/hxreborn/PixelInjector/commit/82f90adefb08688cbddab7980fcf52957ade3934))
* **tweak:** skip an abstract ChargingDetails computePowerIndication ([e1794e5](https://github.com/hxreborn/PixelInjector/commit/e1794e56b60c04cd25be67befb5e442f15c47d80))

## [1.12.0](https://github.com/hxreborn/PixelInjector/compare/v1.11.1...v1.12.0) (2026-10-18)

### Features

* **report:** attach ROM code to reports from non-Pixel phones ([ecd9307](https://github.com/hxreborn/PixelInjector/commit/ecd9307c5f23f155478f169ce620fd2ced8d8662))
* **tweak:** add DownloadChip settings sheet ([f7ea290](https://github.com/hxreborn/PixelInjector/commit/f7ea290c103ade73ed70c40952eb44b4f45c4d67))
* **tweak:** add DownloadChip side, icon and hide options ([189340b](https://github.com/hxreborn/PixelInjector/commit/189340b804bcf25a383eb5faab43f5e0169220ed))
* **tweak:** add DownloadChip status bar progress chip ([7432602](https://github.com/hxreborn/PixelInjector/commit/74326020da0e5c96b2e05c8892c72c22b24add1c))

### Bug Fixes

* **tweak:** add ChargingDetails support for HyperOS 3 ([cf66f23](https://github.com/hxreborn/PixelInjector/commit/cf66f2361752d9f38f6aab150ca14913620debed)), closes [#31](https://github.com/hxreborn/PixelInjector/issues/31)
* **tweak:** add HomeMenuEntry support for Pixel Launcher CP41.260831 ([f0e01ed](https://github.com/hxreborn/PixelInjector/commit/f0e01edfea66cfe475a88a66140d0763bf835b23))
* **tweak:** find the GhFastPass state enum by its constant ([b6e411c](https://github.com/hxreborn/PixelInjector/commit/b6e411c33ac084fbf9a510429b66bad05074dd34))
* **tweak:** read the PillShot app from ScreenshotData.topComponent ([a7eaa63](https://github.com/hxreborn/PixelInjector/commit/a7eaa63f4d9cf3e985da316ff8eea47069a55242))

### Refactor

* rename vague and metaphorical identifiers ([0b1978d](https://github.com/hxreborn/PixelInjector/commit/0b1978dd729bfa2d263c4dc77a82ef5fe0d48ecf))

## [1.11.1](https://github.com/hxreborn/PixelInjector/compare/v1.11.0...v1.11.1) (2026-10-17)

### Bug Fixes

* **hook:** carry DexKit results across hot reload ([efc6f26](https://github.com/hxreborn/PixelInjector/commit/efc6f2651c2b094c7a2eb9f49e099b60047c3ae4)), closes [#28](https://github.com/hxreborn/PixelInjector/issues/28)
* **tweak:** add ExpandNotifications support for Motorola Android 16 ([26f07e4](https://github.com/hxreborn/PixelInjector/commit/26f07e45fd001fbf25cb58fe4c4f18f4babcc936)), closes [#29](https://github.com/hxreborn/PixelInjector/issues/29)
* **tweak:** add HomeMenuEntry support for Pixel Launcher CP3A ([2241eb2](https://github.com/hxreborn/PixelInjector/commit/2241eb2010958e1376d22fdd0ca34029d7161748)), closes [#27](https://github.com/hxreborn/PixelInjector/issues/27)

## [1.11.0](https://github.com/hxreborn/PixelInjector/compare/v1.10.0...v1.11.0) (2026-10-17)

### Features

* **log:** replace the tweak chip row with a tweak filter menu ([7693643](https://github.com/hxreborn/PixelInjector/commit/76936432bb5c22f82ba1f8725a46e0c6db70ba26))
* **update:** collapse the release notes on the update card ([089ef66](https://github.com/hxreborn/PixelInjector/commit/089ef66e35db29596d24207fe0426301206f7b10))

### Bug Fixes

* **hook:** log the class name as member on a missing class ([52be9e6](https://github.com/hxreborn/PixelInjector/commit/52be9e6df6f624fbda90d616db3e26720fb00396))
* **reload:** fade the hot reload list under the action buttons ([4cbb4da](https://github.com/hxreborn/PixelInjector/commit/4cbb4da8b0215c194bb3b492881d4f0bb175b61d))
* **tweak:** add HideAppShortcuts support for Pixel Launcher CP2A ([5c1ddc8](https://github.com/hxreborn/PixelInjector/commit/5c1ddc894b446b3c343359767ce6378e93dc1868)), closes [#25](https://github.com/hxreborn/PixelInjector/issues/25)
* **tweak:** add HomeMenuEntry support for Pixel Launcher CP2A ([7888087](https://github.com/hxreborn/PixelInjector/commit/7888087f1d84fa23f34ed14c6c45d6e356467064)), closes [#26](https://github.com/hxreborn/PixelInjector/issues/26)

## [1.10.0](https://github.com/hxreborn/PixelInjector/compare/v1.9.1...v1.10.0) (2026-10-17)

### Features

* **app:** add a date format setting ([120574f](https://github.com/hxreborn/PixelInjector/commit/120574f35eefa67b6a41eaeed8364c8eb2320ab8))
* **app:** add an about screen with changelog and licenses ([7cd2c02](https://github.com/hxreborn/PixelInjector/commit/7cd2c02519e3009d16f017f1aab2373c40120c41))
* **app:** add button icons and a scrollable log to hot reload ([2c161b3](https://github.com/hxreborn/PixelInjector/commit/2c161b334e7def1328912826ff14d2e367c4fb64))
* **app:** expand every release note from the update card ([bacc86a](https://github.com/hxreborn/PixelInjector/commit/bacc86afcfef472382fbccc56474ab989dcb2668))
* **app:** offer install anyway for a release-signed update ([c53dd43](https://github.com/hxreborn/PixelInjector/commit/c53dd4381ad3f6eb811c6a5d57ae6d129c84f72f))
* **app:** remove hook status sharing ([5364cf3](https://github.com/hxreborn/PixelInjector/commit/5364cf3ac6b37353d851aa3279461b3c6597e57f))
* **app:** show tweak options as compact rows under a divider ([1f682f6](https://github.com/hxreborn/PixelInjector/commit/1f682f6661cfd9a9b18868e19066ddacea5b6b43))
* **hook:** add a PixelInjector row to the home long press menu ([d2a54d6](https://github.com/hxreborn/PixelInjector/commit/d2a54d6592df364d445babcaf3134a4bf91de445))
* **hook:** block swipe dismissal of ongoing notifications ([8a73608](https://github.com/hxreborn/PixelInjector/commit/8a736088e18136d446952b62e7460e2548dbe9c3))
* **hook:** hide app shortcuts in the launcher long press popup ([f42c915](https://github.com/hxreborn/PixelInjector/commit/f42c91576429a42557552940ae8a7c331d917a29))
* **hook:** replace the lock screen fingerprint icon and circle ([6764f5e](https://github.com/hxreborn/PixelInjector/commit/6764f5ec686122062a1a7fef5345263bee758329))
* **hook:** set the heads-up notification display time ([7137782](https://github.com/hxreborn/PixelInjector/commit/713778269fc7783124e712f7b667b2d8def79eb2))
* **hook:** show watts volts amps and temperature while charging ([ccce19c](https://github.com/hxreborn/PixelInjector/commit/ccce19c487b011bc1e814b606927a06473353611))

### Bug Fixes

* **app:** cut a pasted report message at the limit ([0c2c7d7](https://github.com/hxreborn/PixelInjector/commit/0c2c7d79e4363fa27a3127776fc33b382eea567d))
* **app:** hide the report button on the root sleep error ([3fdba93](https://github.com/hxreborn/PixelInjector/commit/3fdba932baa2f3fea7d70e2e56a474531b1fdb48))
* **app:** ignore a failed log archive write ([37cbd4b](https://github.com/hxreborn/PixelInjector/commit/37cbd4b824bbb8d2852bf43c4f97d882d86deccf))
* **app:** read the module log under one lock ([505807a](https://github.com/hxreborn/PixelInjector/commit/505807a8b37cc88209069b4835c25e71c51390ad))
* **app:** redact quoted SSIDs and SD card paths ([4b0a850](https://github.com/hxreborn/PixelInjector/commit/4b0a850e970a3cb0c2daffadb302824533af83c6))
* **app:** reuse the cached GitHub release and back off on rate limits ([c2c973e](https://github.com/hxreborn/PixelInjector/commit/c2c973ecf0ac9e14cb33ed604f762f5d9621e3d6))
* **app:** show the group symbol for a section without a package ([54ace2d](https://github.com/hxreborn/PixelInjector/commit/54ace2daa29d5315ddb84740b598ad160157edb7))
* **app:** write the hot reload log off the main thread ([0a233e3](https://github.com/hxreborn/PixelInjector/commit/0a233e3aa581108cde6f5e86674c75e220ff87db))
* **app:** write the newest report list to the ledger ([cc78a68](https://github.com/hxreborn/PixelInjector/commit/cc78a689ce97edda90c99976cc61eb8ffe671cbe))

### Refactor

* **app:** flatten wrapped conditions and single-branch whens ([5d9fbfd](https://github.com/hxreborn/PixelInjector/commit/5d9fbfd58bfd5173a69f58be13ef119280b8d586))

## [1.9.1](https://github.com/hxreborn/PixelInjector/compare/v1.9.0...v1.9.1) (2026-10-16)

### Bug Fixes

* **app:** ask for root only when su was denied ([61ee5d6](https://github.com/hxreborn/PixelInjector/commit/61ee5d6dedbd9f93a48c355d1a972a76a7d83a31))
* **app:** ignore error lines from processes that died ([a213289](https://github.com/hxreborn/PixelInjector/commit/a213289c9a87ab6bb4f8cb1e83b69b1001ade1d4))
* **app:** label scrubbed log data as redacted ([c1ffced](https://github.com/hxreborn/PixelInjector/commit/c1ffcedc55ad4164da0b6043dfc4015b68064214))
* **app:** note that double tap to sleep needs root for the home app ([ce6f74a](https://github.com/hxreborn/PixelInjector/commit/ce6f74ab4514890a5a0ea8dfdd749531429db5b5))
* **app:** redact phone numbers and advertising IDs from reports ([d9efeeb](https://github.com/hxreborn/PixelInjector/commit/d9efeebf2ffee726cee4c24663966e794d88b471))
* **app:** redact phone numbers without a plus prefix ([e6b8ce9](https://github.com/hxreborn/PixelInjector/commit/e6b8ce96b4542cb78b898e34055e36346c9bbb1e))
* **app:** remove the update check and module log row summaries ([c1d765a](https://github.com/hxreborn/PixelInjector/commit/c1d765a0d128e553fd944e2144623bc5f994820e))
* **app:** report tweaks that log runtime errors as error ([bd73690](https://github.com/hxreborn/PixelInjector/commit/bd73690be9a2ed21cef9c282a036761243d1c583))
* **app:** scope the redaction disclosure to the module log ([c80f698](https://github.com/hxreborn/PixelInjector/commit/c80f698d321635b90209a27f88dbabff1aab6620))
* **app:** show a tweak's runtime error on its tile ([b8a18de](https://github.com/hxreborn/PixelInjector/commit/b8a18de37104383b594e31742aecfd741b186e87))
* **app:** show the update snackbar once ([dfc2801](https://github.com/hxreborn/PixelInjector/commit/dfc2801172da97f0d41595838ed9b867af2d7af2))
* **app:** time out a hot reload that never answers ([0fd14c7](https://github.com/hxreborn/PixelInjector/commit/0fd14c73b552641238f0f905df8d5e2b8c37c5e8))
* **hook:** log why a root sleep failed ([9ea6b4f](https://github.com/hxreborn/PixelInjector/commit/9ea6b4f125e018cdb48ef7e2b613889d866f66ac))
* **hook:** resolve the notifyUpdateLayoutParams overload ([c016d3e](https://github.com/hxreborn/PixelInjector/commit/c016d3eed213c0f59ebbfdf1af578915757da071)), closes [#21](https://github.com/hxreborn/PixelInjector/issues/21)

## [1.9.0](https://github.com/hxreborn/PixelInjector/compare/v1.8.0...v1.9.0) (2026-10-14)

### Features

* **app:** add a switch for automatic update checks ([657ba68](https://github.com/hxreborn/PixelInjector/commit/657ba68fd28bfcca86cfc1e15b07f75c9e0c10f0))
* **app:** add an option to hide unavailable tweaks ([6a635c3](https://github.com/hxreborn/PixelInjector/commit/6a635c3f2ab5d96621665b06052bd586fc33fa93))
* **app:** encrypt developer notes end to end ([af18fce](https://github.com/hxreborn/PixelInjector/commit/af18fce386eb9118ea46649c4325975e97973a59))
* **app:** group settings into updates support privacy and about ([018ef42](https://github.com/hxreborn/PixelInjector/commit/018ef42941cac5395cd6a82e99b5c44af8d6296b))
* **app:** hide package names in section headers unless enabled ([0839355](https://github.com/hxreborn/PixelInjector/commit/083935557c03e752444a76f10cf0ca252e2f45e0))
* **app:** list encryption specs with spec links in the report sheet ([5c08175](https://github.com/hxreborn/PixelInjector/commit/5c08175303d6a9f9a2fb1dd2d54a4a6e0ac76cc9))
* **app:** mark the release note line that fixes your report ([8a872d4](https://github.com/hxreborn/PixelInjector/commit/8a872d4148639f9a76ce3e3e45dbd39fe70f44cf))
* **app:** nest option rows inside their tweak card ([86eda61](https://github.com/hxreborn/PixelInjector/commit/86eda61b2cef26745a1806e68f059ab622609937))
* **app:** show app and tweak icons on dashboard and settings rows ([5559248](https://github.com/hxreborn/PixelInjector/commit/5559248b6eb9c7e39dff92f4be95d6397dfa2fbd))
* **app:** show app icon and label on hot reload rows ([23e5c1b](https://github.com/hxreborn/PixelInjector/commit/23e5c1b97d80895dbe938f8b79d5c06e476b3a67))
* **app:** show each report as status, latest note and issue link ([9e95a8e](https://github.com/hxreborn/PixelInjector/commit/9e95a8e4ea76447bfc589ddbf1b026a7f4c37d4a))
* **app:** stack screens with shared axis and scaled predictive back ([ca20e8c](https://github.com/hxreborn/PixelInjector/commit/ca20e8c57ae72acc44586e7405c931871a56a999))

### Bug Fixes

* **app:** fit settings and report sheets to landscape ([7deb381](https://github.com/hxreborn/PixelInjector/commit/7deb3812bea3f47b12402922191ee7f64ef5bab4))
* **app:** keep sheets below the status bar ([766c617](https://github.com/hxreborn/PixelInjector/commit/766c61746369bad5546ce3c963f0ef6d0022a29a))
* **app:** make sharing hook status opt-in ([77e8b3a](https://github.com/hxreborn/PixelInjector/commit/77e8b3a889f1e71cd7386f17fa03bb9a33208000))
* **app:** open the update from anywhere on the version row ([aed24d4](https://github.com/hxreborn/PixelInjector/commit/aed24d4acda00e9b6d49b1bcfb2bcd2c3263ee4f))
* **app:** rename Send a report to Report a bug ([9174801](https://github.com/hxreborn/PixelInjector/commit/9174801969da38b620c687a174842b708e8e12aa))
* **app:** rewrite report and update copy to say what each screen does ([58abd1b](https://github.com/hxreborn/PixelInjector/commit/58abd1b9f3d8d1591ab53f30a303b3835e54bbe9))
* **app:** scroll the targets list under a transparent action bar ([cc22240](https://github.com/hxreborn/PixelInjector/commit/cc22240589192a4f5ac80b050b7439b5d015f87b))
* **app:** tighten hierarchy of settings reports and update sheets ([8d08017](https://github.com/hxreborn/PixelInjector/commit/8d08017fbe498cae927ca91a8d7eee42ab0255c0))

### Refactor

* **app:** remove the module log button from the toolbar ([58b0aaf](https://github.com/hxreborn/PixelInjector/commit/58b0aaf014df2807a38ff35c63c3e65507e1bc7d))

## [1.8.0](https://github.com/hxreborn/PixelInjector/compare/v1.7.1...v1.8.0) (2026-10-13)

### Features

* **app:** send private reports and install updates in the app ([c111617](https://github.com/hxreborn/PixelInjector/commit/c111617df9a1be7bc57a859dacf354d8038f0bd7))
* **app:** show the conversation on each report ([18ccff4](https://github.com/hxreborn/PixelInjector/commit/18ccff43b7e7fd2ea78dd28ae85c57382d320302))

## [1.7.1](https://github.com/hxreborn/PixelInjector/compare/v1.7.0...v1.7.1) (2026-10-12)

### Bug Fixes

* **hook:** hook the View empty shade when the Compose one is missing ([d806dff](https://github.com/hxreborn/PixelInjector/commit/d806dff5e8360bb96eec89868511cdce98097315))

## [1.7.0](https://github.com/hxreborn/PixelInjector/compare/v1.6.0...v1.7.0) (2026-10-05)

### Features

* **app:** draw a scrollbar on the dashboard list ([b6b82f7](https://github.com/hxreborn/PixelInjector/commit/b6b82f7b5de2de47df312de04e2e48e8e2e5d84a))
* **hook:** add GH FastPass closing the approved 2FA dialog in the GitHub app ([b936f16](https://github.com/hxreborn/PixelInjector/commit/b936f16385b5dadef6466fd07c2d73581337b25e))

### Bug Fixes

* **app:** register the prefs listener before sending the first snapshot ([3801d51](https://github.com/hxreborn/PixelInjector/commit/3801d51af747b246df5eed9e4faf4a45680970ee))
* **hook:** catch failures inside the posted confirm retries ([043d61f](https://github.com/hxreborn/PixelInjector/commit/043d61f797d3c0d1e0d932e104511821c710dbc6))
* **hook:** drop the DexKit bridge reference before closing it ([d1e9d65](https://github.com/hxreborn/PixelInjector/commit/d1e9d65303363e637780194ee6fe6758e4507cd2))
* **hook:** keep the unlock sound while Biometric Bypass is off ([ef4d909](https://github.com/hxreborn/PixelInjector/commit/ef4d909d304dfa36269f21b40760552aa0d261c2))

### Refactor

* **app:** collapse single line lambdas in the prefs sync and log parser ([82f2c45](https://github.com/hxreborn/PixelInjector/commit/82f2c450e7e13a5961fdd85d9fe3bf865eeb2b8b))
* **hook:** name every bindings value and pending state explicitly ([3dfe6d9](https://github.com/hxreborn/PixelInjector/commit/3dfe6d9efc4a335785af700869c48187743b2d32))
* **util:** catch only missing members in the reflection helpers ([c28c464](https://github.com/hxreborn/PixelInjector/commit/c28c4645813f2c5872bff4ae06b193e89d460eae))

## [1.6.0](https://github.com/hxreborn/PixelInjector/compare/v1.5.0...v1.6.0) (2026-10-05)

### Features

* **app:** exit the toolbar on scroll and morph buttons, toggles, checkboxes and menu items ([c76340b](https://github.com/hxreborn/PixelInjector/commit/c76340b50f87ca149abe82f934465adffae6123d))

### Bug Fixes

* **app:** shrink the collapsed dashboard title and right align link tile chevrons ([2710bc0](https://github.com/hxreborn/PixelInjector/commit/2710bc03673334f190da1240e0eb8b1c26309d4e))

### Refactor

* **app:** replace the scrollbar gist with the material3 scrollbar modifier ([ab0a501](https://github.com/hxreborn/PixelInjector/commit/ab0a501e327edad124ab5f589e6cdaa74d2cfe95))

## [1.5.0](https://github.com/hxreborn/PixelInjector/compare/v1.4.2...v1.5.0) (2026-10-04)

### Features

* **app:** list every hooked process in the hot reload sheet ([c603a2b](https://github.com/hxreborn/PixelInjector/commit/c603a2b665dca20a698ab487a6c14133ca9f96d7))

### Bug Fixes

* **app:** decode the loaded version chip as major.minor.patch ([54c9f9f](https://github.com/hxreborn/PixelInjector/commit/54c9f9fc5485cbd9d0f2fd347045021b37d63160))

## [1.4.2](https://github.com/hxreborn/PixelInjector/compare/v1.4.1...v1.4.2) (2026-10-02)

### Bug Fixes

* **module:** accept hot reload in processes without a target ([1302ed4](https://github.com/hxreborn/PixelInjector/commit/1302ed4f4f0f7f8f453e34c07f7971cbbb78374d))

## [1.4.1](https://github.com/hxreborn/PixelInjector/compare/v1.4.0...v1.4.1) (2026-10-02)

### Bug Fixes

* **hook:** lock the phone before double tap to sleep turns the screen off ([aa1725b](https://github.com/hxreborn/PixelInjector/commit/aa1725b3274d8d5acf87b72dda96e2fe924f4f03))

## [1.4.0](https://github.com/hxreborn/PixelInjector/compare/v1.3.0...v1.4.0) (2026-10-01)

### Features

* **hook:** add Empty Shade to replace the empty shade text and icon ([767f39f](https://github.com/hxreborn/PixelInjector/commit/767f39fdfb45ac05f8755cc1bc040d0b93151264))

## [1.3.0](https://github.com/hxreborn/PixelInjector/compare/v1.2.0...v1.3.0) (2026-09-28)

### Features

* **hook:** add a skip or only-selected app filter to PillShot ([d85eed1](https://github.com/hxreborn/PixelInjector/commit/d85eed197297c1babb6bc25dd6a75e185d397f26)), closes [#10](https://github.com/hxreborn/PixelInjector/issues/10)

### Refactor

* **app:** put Copy after Close in the hot reload sheet ([18eb7db](https://github.com/hxreborn/PixelInjector/commit/18eb7db883343567e88d3570ff92708522e8a967))

## [1.2.0](https://github.com/hxreborn/PixelInjector/compare/v1.1.0...v1.2.0) (2026-09-24)

### Features

* **hook:** add KDE Connect Quiet to block the Wi-Fi multicast lock ([cac024b](https://github.com/hxreborn/PixelInjector/commit/cac024b468aab1d3e873c4bd55699a0cb9cba7dd))

## [1.1.0](https://github.com/hxreborn/PixelInjector/compare/v1.0.2...v1.1.0) (2026-09-07)

### Features

* **app:** add a confirm sound picker for Biometric Bypass ([c51ee18](https://github.com/hxreborn/PixelInjector/commit/c51ee188b01bd64b65e5deb7b4f42207a73b4ce3))

### Bug Fixes

* **hook:** drop the click sound when BiometricBypass taps confirm ([2928fd0](https://github.com/hxreborn/PixelInjector/commit/2928fd05ba141d6142a8463bd64a52ca6d653155))
* **hook:** press the power key instead of goToSleep in SleepSignal ([3dd59c2](https://github.com/hxreborn/PixelInjector/commit/3dd59c2766155b4853a0638f4f8d95e3b72e444f))

## [1.0.2](https://github.com/hxreborn/PixelInjector/compare/v1.0.1...v1.0.2) (2026-09-06)

### Bug Fixes

* **hook:** hook ImageCaptureImpl in PillShot for Android 14 and 15 ([8495322](https://github.com/hxreborn/PixelInjector/commit/8495322b8744c66b73579914a00012eca6909f73))

## [1.0.1](https://github.com/hxreborn/PixelInjector/compare/v1.0.0...v1.0.1) (2026-09-06)

### Bug Fixes

* **app:** open the dashboard at the top on cold start ([e41f73a](https://github.com/hxreborn/PixelInjector/commit/e41f73a62a00918357046d7370d22a70e194881d))

## 1.0.0 (2026-09-06)

### Features

* **app:** add companion app ([96cce4a](https://github.com/hxreborn/PixelInjector/commit/96cce4ad24012300b6669fdd4cbc13cc9c8064ff))
* **hook:** add Dialer tweak ([5aa5d35](https://github.com/hxreborn/PixelInjector/commit/5aa5d357c4c89a74b7778679a38385a4580d90ef))
* **hook:** add Files tweak ([c842dbd](https://github.com/hxreborn/PixelInjector/commit/c842dbda0a0868a0181163f0e53c6af9cc1e8101))
* **hook:** add Gboard tweak ([e7e49a3](https://github.com/hxreborn/PixelInjector/commit/e7e49a3dc154ae3fd4a9d4f7157b9181d80cd573))
* **hook:** add launcher tweaks ([18e1a9d](https://github.com/hxreborn/PixelInjector/commit/18e1a9ddddcbd1d24ba8ca460905e2ce6ccee0d5))
* **hook:** add module entry with tweak registry and hot reload ([98ee2b7](https://github.com/hxreborn/PixelInjector/commit/98ee2b71ed3138aa7cae34dc086c7f767149c103))
* **hook:** add System UI tweaks ([be103fb](https://github.com/hxreborn/PixelInjector/commit/be103fb020d9ecaa028c4691613bae33d9bde890))
* **hook:** add system_server tweaks ([6a581e3](https://github.com/hxreborn/PixelInjector/commit/6a581e33f3181ece51c3c324971309e3dcf933ea))
