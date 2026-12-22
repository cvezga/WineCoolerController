# WineCoolerController

![docs/images/ui.png](docs/images/ui.png)

WineCoolerController is a Spring Boot application for a two-chamber thermoelectric wine cooler. It supports emulated GPIO and temperature readings for development (the default), or real GPIO outputs and DS18B20 readings when configured for hardware. The project targets a Raspberry Pi, but verify the exact board, operating system, GPIO provider, wiring, and loads before deployment.

The hardware concept uses a Peltier module with fans for hot-side heat removal and chamber air circulation. A TEC1-12710 and a cooler for approximately eight bottles have been considered; these are design assumptions, not verified compatibility or safety ratings.

> **Safety:** This application is not a safety controller. Do not rely on it as the sole protection against overheating, sensor failure, or electrical faults. Verify the complete circuit and independent protections before connecting a load.

## Features

- Separate upper and lower chamber state and temperature control.
- Emulated GPIO and simulated temperature readings by default; optional real GPIO and 1-Wire sensor implementations.
- Temperature history stored in an embedded H2 database and shown on a chart page.
- A web dashboard and HTTP endpoints under `/api/v1`.

## Temperature history

Readings and the upper/lower target temperatures selected in the dashboard are stored in the embedded H2 database at `./data/temperature-history`, relative to the application working directory, and remain available after restarts. When a chamber has no saved target, its target falls back to `temp.temperature.default` from `application.properties`. The readers record chart data no more often than once every five minutes. The `/chart` page defaults to the previous day; custom ranges use local date/time in `yyyy-MM-dd HH:mm` format and must span at least one hour. Back up the `data` directory to preserve history and saved targets.

## Hardware

| Component | Purpose |
|---|---|
| Intended target board | Raspberry Pi 3 Model B+; verify compatibility with the actual operating system and hardware |
| DS18B20 temperature sensor | Measures the temperature inside the cooler |
| Peltier module, e.g. TEC1-12710 | Provides thermoelectric cooling |
| Heat sink and fan(s) | Remove heat from the Peltier hot side and move air |
| Relay module(s) or suitable DC switching device(s) | Switch the Peltier/fan power circuits from GPIO control signals |
| DC power supply | Supplies the Peltier module and fans |

A 12 V, 12.5 A (150 W) supply has been considered for the Peltier setup. Confirm the actual current and voltage requirements of every load before selecting the power supply and switching hardware.

### Electrical safety

- **Never power a Peltier module or fan directly from a Raspberry Pi GPIO pin.** GPIO pins provide control signals only.
- Use a separate, correctly rated power circuit for the Peltier module and fans.
- Verify relay/module ratings for the actual **DC** load. Do not assume an AC rating is suitable for switching the same current at DC.
- Use suitable fusing, wire gauge, connectors, and power-supply capacity.
- The Peltier hot side needs a properly mounted heat sink and reliable airflow. Do not run the Peltier module without adequate hot-side cooling.
- Establish a safe output state for startup, shutdown, sensor failure, and application errors.
- Confirm whether each relay is active-high or active-low before connecting the load.

## Software

| Item | Details |
|---|---|
| Java | JDK 25 (`java.version` in `pom.xml`) |
| Build | Maven Wrapper (`./mvnw`) |
| Framework | Spring Boot 4.1.2 |
| GPIO library | Pi4J 4.0.2 |
| Real temperature input | DS18B20 via Linux 1-Wire |

Build from the repository root and run the packaged application from the same directory if you want the database to remain under `./data`:

```bash
./mvnw clean package
java -jar target/WineCoolerController-0.1.3-SNAPSHOT.jar
```

The default GPIO mode is `emulated`. To select real GPIO, pass `--winecooler.gpio.mode=real` when launching the JAR. Use real mode only after configuring and checking the hardware described below.

## Raspberry Pi configuration

### 1. Enable 1-Wire

Enable the 1-Wire interface in the installed Raspberry Pi OS using its supported system configuration mechanism, then reboot if necessary.

Check that the kernel exposes the 1-Wire devices:

```bash
ls /sys/bus/w1/devices/
```

A DS18B20 normally appears as a directory whose name starts with `28-`. The real reader discovers `28-*` devices under `/sys/bus/w1/devices` when the application starts and uses the two configured sensor IDs shown in the configuration table. Make sure both configured devices are present before starting the application; discovery is not continuously refreshed.

```bash
cat /sys/bus/w1/devices/28-*/w1_slave
```

The reader checks the DS18B20 CRC response and ignores sensors that do not match either configured ID. A failed or invalid read is logged, but it does not trigger a dedicated sensor-fault shutdown; see [Operational limitations](#operational-limitations).

### 2. Check GPIO access

The real GPIO implementation uses Pi4J and BCM GPIO numbering. Confirm Pi4J's requirements and GPIO permissions for the Linux user that will run the application.

The relay assignments in `application.properties` are:

| Chamber | Light | Internal fan | External fan | Peltier |
|---|---:|---:|---:|---:|
| Upper | BCM 6 | BCM 13 | BCM 19 | BCM 26 |
| Lower | BCM 21 | BCM 20 | BCM 16 | BCM 12 |

The real GPIO implementation is active-low: a LOW output means logically on; HIGH is initialized and used as off. Verify the relay module's input polarity and the physical wiring for every output before connecting loads. Do not confuse BCM numbers with physical header pin numbers.

## Current application settings

The following values come from `src/main/resources/application.properties`:

| Setting | Configured value | Behavior |
|---|---|---|
| GPIO mode | `emulated` | Change to `real` to select Pi4J GPIO. |
| Upper sensor | `28-000000232521`, offset `0` °C | Real reader selects this configured sensor ID. |
| Lower sensor | `28-000000227c74`, offset `+0.25` °C | Offset is exposed by the reader but is not applied to the chamber temperature used by control. |
| Initial default target | `12` °C | The two chamber thresholds start at `11` °C off and `13` °C on. |
| Adjustable target bounds | `6`–`19` °C | Bounds used by the temperature adjustment controls. |
| Cooling evaluation | Every `500` ms | The active scheduled control loop reads temperatures and evaluates both chambers at this rate. |
| Fan timeout check | Every `250` ms | Checks whether the configured fan cooldown has elapsed. |
| Chart history interval | At most once every `5` minutes | Applies to real and emulated readers. |

`temp.read_sensors.every_seconds=5` and `temp.evaluate_cooling_conditions.every_seconds=5` are present in the properties file but are not used by the active scheduled control loop. Do not treat them as the effective polling interval.

## Web interface and endpoints

- Open `http://localhost:8080/` for the dashboard and `http://localhost:8080/chart` for the history chart.
- `GET /api/v1/temperature` returns the upper and lower readings; `GET /api/v1/temperature/limits` returns the configured bounds.
- Temperature-history data is available from `GET /api/v1/chart`. With no range parameters it returns the previous day. For a custom range, supply both `start` and `end` in `yyyy-MM-dd HH:mm` format; the range must be at least one hour.
- Chamber and relay control endpoints are also exposed under `/api/v1`.

No authentication is configured by this project. Restrict access to the application and its control endpoints to trusted users and networks.

## Temperature control and operational limitations

The active control loop compares each chamber reading to its thresholds: it requests cooling above `13` °C and stops the Peltier below `11` °C at the defaults. The default target and limits can be adjusted through the application's controls; the configured sensor offsets are not currently applied to the chamber temperatures used for this control decision.

When cooling is requested to stop, the fans are left on for a configured three-minute cooldown. However, the low-temperature check can request the stop repeatedly and reset the cooldown timestamp, so do not assume the fans will always stop after a fixed three-minute period.

Missing sensors, CRC failures, or read errors do not cause a dedicated fail-safe state. A chamber may start with a zero reading if its sensor has not provided valid data, and a later failed read can leave a cached value in use. These conditions can affect the cooling decision; provide independent temperature monitoring and protection appropriate for the hardware.

## Running as a system service

No `systemd` unit is included in the repository. If you create one for unattended operation, set and verify:

- The absolute path to the Java executable.
- The absolute path to `target/WineCoolerController-0.1.3-SNAPSHOT.jar`.
- The working directory; the H2 database path is relative to it.
- The GPIO mode and any application configuration.
- The Linux user/group and permissions required for GPIO access.
- The desired restart policy and log handling.

Use the actual paths, user, and group for the target system rather than assumed values. Verify startup, shutdown, GPIO states, and database persistence with the intended service configuration before connecting the cooling load.

## Troubleshooting

### No DS18B20 device appears

- Check that 1-Wire is enabled.
- Check the sensor wiring and required pull-up resistor.
- Reboot if the interface was just enabled.
- Run `ls /sys/bus/w1/devices/` again and look for a `28-...` device.

### Temperature readings are missing or unexpected

- Confirm the configured sensor IDs match the devices present under `/sys/bus/w1/devices/`.
- Inspect each sensor's `w1_slave` file and check wiring and power.
- Restart the application after correcting sensor availability; the real reader discovers devices at startup.

### GPIO or relay does not behave as expected

- Confirm the GPIO numbering convention and physical wiring.
- Confirm the relay's active level (active-high or active-low).
- Verify the GPIO library setup and Linux permissions.
- Test the control output without the Peltier power load connected.

### Peltier or heat sink becomes too hot

- Switch off the cooling load if heat removal is inadequate.
- Check heat-sink contact, fan operation, airflow, and power-supply ratings.
- Do not operate the Peltier module without adequate hot-side cooling.

Before deployment, verify the relay assignments, active level, and independent fault protections against the actual circuit.
