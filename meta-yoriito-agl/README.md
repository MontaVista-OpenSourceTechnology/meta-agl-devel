# Yoriito for AGL Wrynose

The AGL SDV flow demo enables this layer to build Kura, its C++ client and
the VSS model. The recipes are adapted from JASPAR's
[meta-yoriito 0.1.0](https://github.com/yoriito/meta-yoriito/tree/972d700c31648cd6f7e707760850485fa443997d).
The upstream license and attribution accompany the recipes in
[LICENSE](LICENSE) and [NOTICE.md](NOTICE.md).

That upstream release declares Scarthgap compatibility and requires
`rust-bin-layer`. Its Kura recipe inherits `cargo_bin` and permits network
access during compilation. This layer uses Wrynose's Cargo toolchain and
fetches the locked crates with BitBake. It handles the Wrynose unpack
directory layout and packages the consumer protobuf definitions used by
the demo's grpcurl client. Kura and the VSS model remain pinned to the
versions used by the demo.

The collection name matches upstream's `yoriito-layer`. Once upstream
supplies compatible recipes, pin that revision in the AGL manifest and
switch the demo feature's BBLAYERS entry to the upstream checkout. Enable
one provider at a time. Verify that the replacement supplies the Kura
service, the VSS model and the client definitions in /usr/share/yoriito/proto.
