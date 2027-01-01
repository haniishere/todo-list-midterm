# Git workflow
The local repository contains real commits and these stage branches, branched from develop:
1. feature/01-domain
2. feature/02-initial (tag: initial-version)
3. feature/03-refactor
4. feature/04-uml
5. feature/05-git
6. feature/06-delivery
The local develop branch was fast-forwarded after each stage; main contains the final content.
The script scripts/publish-github.ps1 pushes the base commit to main/develop in an empty private personal repository, pushes each feature branch, creates and merges six actual GitHub PRs into develop, then merges a seventh PR from develop to main. It verifies remote main has the same tree as local main. Until that script completes, the PRs and online repository have not been verified.
The commits follow type: English imperative summary (at most 72 characters).
No credentials or remote access tokens are included in the archive.
