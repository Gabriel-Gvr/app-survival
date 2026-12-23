# Contributing

Bug reports, device reports and pull requests are welcome.

## Contributor License Agreement

The plugin is dual licensed (AGPL-3.0 and a commercial license, see [LICENSING.md](./LICENSING.md)).
To keep offering both, every contribution must be licensable under both. By opening a pull request you
agree that:

1. You wrote the contribution, or have the right to submit it.
2. You grant Gabriel Vieira a perpetual, worldwide, non-exclusive, royalty-free, irrevocable license to
   use, copy, change, sublicense and distribute your contribution under the AGPL-3.0, under commercial
   licenses, or under any other license.
3. You keep the copyright of your contribution.

Pull requests are only merged after the author states agreement in the pull request description:
"I agree to the Contributor License Agreement in CONTRIBUTING.md."

## Before opening a pull request

- Run `scripts/test.sh` (JS and Android unit tests).
- If the change touches device behaviour, say which device and Android version you tested on, using the
  scripts in `scripts/device/`.
