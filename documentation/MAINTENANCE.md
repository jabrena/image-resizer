# Maintenance

Some **User prompts** designed to help in the maintenance of this repository.

## Begin a new release

### Bump a new Snapshot version

```bash
# Maven command to update the maven version to next minor version
./mvnw versions:set -DnewVersion=0.2.0
./mvnw versions:commit

```

## Finish a release

```bash
# Prompt to provide a release changelog
Can you update the current changelog for 0.17.0 comparing git commits in relation to 0.16.0 tag. Use  @https://keepachangelog.com/en/1.1.0/  rules

```

## Release process

- [ ] Update CHANGELOG.md
- [ ] Remove SNAPSHOT from .xml, .md & pom.xml
- [ ] Review git changes for hidden issues (Manual) https://github.com/jabrena/plinth/compare/0.16.0...feature/release-0170
- [ ] Verify if all features were tested propertly
- [ ] Review if Agents need to add more Skills
- [ ] Review Skill validation output
- [ ] Review Skill security validation
- [ ] Last review in docs (Manual)
- [ ] Refresh public skills/ release output with `./mvnw clean install -pl skills-generator -P release`
- [ ] Verify that Pipeline is in Green

---

- [ ] Update Skills Registry
- [ ] Tag repository
- [ ] Create article
- [ ] Communicate in social media

---

```bash
## Tagging process
git tag --list
git tag 0.16.0
git push --tags
```
