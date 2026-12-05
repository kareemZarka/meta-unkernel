# meta-unkernel

A Yocto Project layer that builds root images for
[unkernel](https://unkernel.dev). unkernel runs Linux compiled to WebAssembly,
in a browser or in Node.js. Its user space is plain aarch64, run by a JIT.

With `MACHINE = "unkernel"`, any image works as it is, `core-image-minimal`
included. This layer builds only the root disk. The kernel comes from
unkernel's own release.

## Build

```sh
scripts/build.sh                    # core-image-minimal, in a Debian 13 container (Podman)
scripts/build.sh core-image-base    # any other image
WORK=/big/disk scripts/build.sh     # build directory (default ../meta-unkernel-build)
```

The script uses `bitbake-setup` for poky-wrynose, adds this layer and enables
the fragment `machine/unkernel`. The result is
`tmp/deploy/images/unkernel/<image>-unkernel.rootfs.ext4`.

In an existing build:

```sh
bitbake-layers add-layer /path/to/meta-unkernel
bitbake-config-build enable-fragment machine/unkernel   # or MACHINE = "unkernel"
bitbake core-image-minimal
```

## Boot

```sh
npx unkernel --distro tmp/deploy/images/unkernel/core-image-minimal-unkernel.rootfs.ext4
```

You get a login on unkernel's console as `user` (no password, passwordless
sudo).

### In the browser

Every image build also deploys `unkernel-web`: unkernel's browser SDK and
kernel (from its npm package, checksummed in the recipe), xterm.js and a page
that boots the image. Serve the deploy directory with HTTP Range support and
open the page:

```sh
cd tmp/deploy/images/unkernel
npx http-server -p 8080     # any server with Range support; python's http.server has none
# http://localhost:8080/unkernel-web/?image=../core-image-minimal-unkernel.rootfs.ext4
```

`scripts/publish-pages.sh tmp/deploy/images/unkernel` puts the page and the
image on the `gh-pages` branch for GitHub Pages. The page runs the kernel on
one CPU without network.

## What the machine does

- Tune: cortexa57 (armv8-a with CRC). unkernel's JIT has no SVE, PAC, BTI or
  MTE. This tune shares its package architecture, and so its sstate, with
  qemuarm64.
- Kernel: `linux-dummy`. unkernel brings its own kernel, with no modules.
- Image: ext4 labelled `kwroot`, the label unkernel looks for.
- `kw-distro`, pulled in for every image, adds:
  - the inittab lines that start unkernel's console (`kwbox tty login` on
    hvc0) and its services (`/usr/lib/kw/rc`);
  - `/usr/lib/kw-distro`;
  - the sudoers entry for `user`.
- `EXTRA_IMAGEDEPENDS` deploys `unkernel-web` next to the image.
- The class `unkernel-image`, added to every image, creates `user` and writes
  `/usr/lib/kw-image`, an id that changes with every build.

The image must use sysvinit or busybox init. unkernel does not support
systemd as PID 1. The image must not contain kwbox or `/usr/lib/kw`; unkernel
overlays its own.

## Not done yet

- erofs with zstd, the format of upstream's images (smaller, streams over
  HTTP).
- Building unkernel's kernel (`unkernel.wasm`) in Yocto.

## License

MIT
