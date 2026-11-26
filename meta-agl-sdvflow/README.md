# VeloRT and VeloFlux

Enable the `agl-sdvflow` feature in an AGL master checkout and build either
component for the selected machine. For example, to build both for x86-64:

```sh
source meta-agl/scripts/aglsetup.sh -m qemux86-64 -b build-sdvflow agl-sdvflow
bitbake velort veloflux
```

The `velort` package installs the `velort` MQTT broker and the `velort_cli`
client. On the target, `systemctl start velort.service` starts the broker
with `/etc/velort/velort.conf`, which listens on 127.0.0.1 port 1883.

The `veloflux` package provides the stream processing engine and
`veloflux.service`. Add either package to an image through `IMAGE_INSTALL`.
