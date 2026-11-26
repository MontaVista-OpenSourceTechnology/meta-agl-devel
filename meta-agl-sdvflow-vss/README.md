# BusMirror to VSS demo

`asc2busmirror` replays a synthetic CAN trace to the VeloRT broker on
`vehicle/busmirror`. VeloFlux decodes the frames using the supplied schema.
The demo pipeline selects `can2__200__FL` and sends it to Kura as
`Vehicle.Speed` on the VISS producer port (50053).

```sh
source meta-agl/scripts/aglsetup.sh -m qemux86-64 -b build-sdvflow-demo agl-sdvflow-demo
bitbake sdvflow-velo-image
```

The same feature can be used with `-m raspberrypi5`. The following command
reads the signal from the VISS consumer port on a running image.

```sh
grpcurl -plaintext -import-path /usr/share/yoriito/proto \
    -proto yoriito/viss/v1/consumer.proto -d '{"path":"Vehicle.Speed"}' \
    127.0.0.1:50052 yoriito.viss.v1.consumer.VISS/GetCurrent
```

The demo feature enables [meta-yoriito-agl](../meta-yoriito-agl/) for the Kura
server, client libraries and VSS model. That layer documents the Wrynose
adaptations and how to replace them with the upstream Yoriito layer.

The `veloflux-busmirror-schema` package supplies
`/etc/veloflux/vehicle-busmirror.zip`. The VeloFlux recipe builds this archive
from `distros/sdv/tests/data/busmirror/` at the same source revision as the
engine. To build only the archive, run `bitbake -c busmirror_schema veloflux`
in the demo build environment.
