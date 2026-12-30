### Summary

<!-- Describe what this pull request changes and why. -->

Closes #

### Affected Scope

- [ ] `patches/` (Kotlin bytecode patches or fingerprints)
- [ ] `extensions/newx/` or `extensions/shared/`
- [ ] Resources (`strings.xml`, icons, assets)
- [ ] Documentation / CI / Homepage

### Verification

- [ ] `:extensions:newx:testDebugUnitTest` and `:patches:test` pass
- [ ] `:extensions:newx:lintRelease`, `:patches:animalsnifferMain`, `:patches:checkStringResources`, `:patches:checkExtensionDescriptors`, and `:patches:lintNewxResolvers` pass
- [ ] Verified patch application on supported stock X versions (`12.48.1`–`12.51.0-prod.01`)
- [ ] Checked that no personal data, tokens, or unrelated files are included
