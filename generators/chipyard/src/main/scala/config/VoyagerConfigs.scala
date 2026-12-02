package chipyard

import org.chipsalliance.cde.config.Config

// Voyager-integrated configs
class E4M3x16x16
    extends Config(
      new voyager.WithVoyager("E4M3", 16, 16, 1024, 1024, 1024, 5.0, "generic") ++
        new chipyard.harness.WithVoyagerVerification ++
        new freechips.rocketchip.subsystem.WithoutTLMonitors ++
        new chipyard.config.WithSystemBusWidth(128) ++
        new VoyagerRocketConfig
    )

class Posit8x16x16
    extends Config(
      new voyager.WithVoyager("P8_1", 16, 16, 1024, 1024, 1024, 5.0, "generic") ++
        new chipyard.harness.WithVoyagerVerification ++
        new freechips.rocketchip.subsystem.WithoutTLMonitors ++
        new chipyard.config.WithSystemBusWidth(128) ++
        new VoyagerRocketConfig
    )

class INT8x16x16
    extends Config(
      new voyager.WithVoyager("INT8", 16, 16, 1024, 1024, 1024, 5.0, "generic") ++
        new chipyard.harness.WithVoyagerVerification ++
        new freechips.rocketchip.subsystem.WithoutTLMonitors ++
        new chipyard.config.WithSystemBusWidth(128) ++
        new VoyagerRocketConfig
    )

class MXINT8x16x16
    extends Config(
      new voyager.WithVoyager("MXINT8", 16, 16, 1024, 1024, 1024, 5.0, "generic", "E8M0") ++
        new chipyard.harness.WithVoyagerVerification ++
        new freechips.rocketchip.subsystem.WithoutTLMonitors ++
        new chipyard.config.WithSystemBusWidth(128) ++
        new VoyagerRocketConfig
    )

class MXNF4x64x64
    extends Config(
      new voyager.WithVoyager("MXNF4", 64, 64, 1024, 1024, 1024, 5.0, "generic", "E5M3", true, true, true) ++
        new chipyard.harness.WithVoyagerVerification ++
        new freechips.rocketchip.subsystem.WithoutTLMonitors ++
        new chipyard.config.WithSystemBusWidth(256) ++
        new voyager.WithMaxBurstSize(128) ++
        new VoyagerRocketConfig
    )

class E4M3x32x64
    extends Config(
      new voyager.WithVoyager("E4M3", 32, 64, 1024, 1024, 1024, 5.0, "generic") ++
        new chipyard.harness.WithVoyagerVerification ++
        new freechips.rocketchip.subsystem.WithoutTLMonitors ++
        new chipyard.config.WithSystemBusWidth(256) ++
        new VoyagerRocketConfig
    )

class E4M3x32x32
    extends Config(
      new voyager.WithVoyager("E4M3", 32, 32, 1024, 1024, 1024, 5.0, "generic") ++
        new chipyard.harness.WithVoyagerVerification ++
        new freechips.rocketchip.subsystem.WithoutTLMonitors ++
        new chipyard.config.WithSystemBusWidth(256) ++
        new VoyagerRocketConfig
    )

class E4M3x16x32
    extends Config(
      new voyager.WithVoyager("E4M3", 16, 32, 1024, 1024, 1024, 5.0, "generic") ++
        new chipyard.harness.WithVoyagerVerification ++
        new freechips.rocketchip.subsystem.WithoutTLMonitors ++
        new chipyard.config.WithSystemBusWidth(128) ++
        new VoyagerRocketConfig
    )

class E4M3x8x16
    extends Config(
      new voyager.WithVoyager("E4M3", 8, 16, 1024, 1024, 1024, 5.0, "generic") ++
        new chipyard.harness.WithVoyagerVerification ++
        new freechips.rocketchip.subsystem.WithoutTLMonitors ++
        new chipyard.config.WithSystemBusWidth(64) ++
        new VoyagerRocketConfig
    )

class E4M3x8x8
    extends Config(
      new voyager.WithVoyager("E4M3", 8, 8, 1024, 1024, 1024, 5.0, "generic") ++
        new chipyard.harness.WithVoyagerVerification ++
        new freechips.rocketchip.subsystem.WithoutTLMonitors ++
        new chipyard.config.WithSystemBusWidth(64) ++
        new VoyagerRocketConfig
    )

class E4M3x4x8
    extends Config(
      new voyager.WithVoyager("E4M3", 4, 8, 1024, 1024, 1024, 5.0, "generic") ++
        new chipyard.harness.WithVoyagerVerification ++
        new freechips.rocketchip.subsystem.WithoutTLMonitors ++
        new chipyard.config.WithSystemBusWidth(32) ++
        new VoyagerRocketConfig
    )

class VoyagerDebugConfig
    extends Config(
      new voyager.WithVoyager("E4M3", 16, 16, 1024, 1024, 1024, 5.0, "generic") ++
        new chipyard.harness.WithVoyagerVerification ++
        new VoyagerRocketConfig
    )

class VoyagerRocketConfig
    extends Config(
      new voyager.WithDefaultMaxBurstSize ++
        new WithVoyagerScratchpad ++
        new freechips.rocketchip.rocket.WithNHugeCores(1) ++ // single rocket-core
        new chipyard.config.AbstractConfig
    )

// Replace AbstractConfig's 64 KiB mbus scratchpad with Voyager's banked
// scratchpad on the system bus. The compiler, the testbench's VPI backdoor
// (SoCMemory) and this config must agree on the geometry, so it comes from
// the same environment variables; the defaults match SoCMemory's.
//
// voyager.CanHaveBankedScratchpad in DigitalTop builds the banks from
// BankedScratchpadKey. testchipip's scratchpad fragments also register
// testchipip's injector, which would build a second, interleaved copy from
// the same key, so this fragment removes that injector.
class WithVoyagerScratchpad
    extends Config(
      new WithoutTestchipipScratchpadInjector ++
        new testchipip.soc.WithSbusScratchpad(
          base     = 0x40000000L,
          size     = sys.env.get("SCRATCHPAD_SIZE").map(v => BigInt(v)).getOrElse(BigInt(8 * 1024 * 1024)),
          banks    = sys.env.get("NUM_BANKS").map(_.toInt).getOrElse(8),
          subBanks = sys.env.get("NUM_SUBBANKS").map(_.toInt).getOrElse(1),
        ) ++
        new testchipip.soc.WithNoScratchpads
    )

class WithoutTestchipipScratchpadInjector
    extends Config((site, here, up) => {
      case testchipip.soc.SubsystemInjectorKey =>
        up(testchipip.soc.SubsystemInjectorKey) - testchipip.soc.BankedScratchpadInjector
    })
