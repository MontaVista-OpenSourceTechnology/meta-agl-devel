SUMMARY = "Headless VeloRT, VeloFlux and Yoriito vehicle signal demo"
LICENSE = "MIT"

inherit core-image

IMAGE_FEATURES += "ssh-server-openssh"
IMAGE_INSTALL:append = " sdvflow-demo kura-client grpcurl-bin"
