package org.firstinspires.ftc.teamcode.Mechanisms;

import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static dev.nextftc.units.Units.Degrees;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Data.Alliance;
import org.firstinspires.ftc.teamcode.Data.RingoPIDController;
import org.firstinspires.ftc.teamcode.Data.RobotMap;

import java.time.Instant;
import java.util.HashMap;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.sensors.NextDigitalSensor;
import dev.nextftc.hardware.webcams.NextLimelight;
import dev.nextftc.robot.Mechanism;
import dev.nextftc.robot.Telemetry;
import dev.nextftc.units.measuretypes.Angle;
import kotlin.jvm.internal.Lambda;

public class TurretLimelightMechanism implements Mechanism {

    private final ElapsedTime timer = new ElapsedTime();
    double runtime = timer.seconds();
    public NextMotor turretLL = new NextMotor("3C");
    public NextLimelight limelight = new NextLimelight("limelight");

    LLResult resultLL;

    NextDigitalSensor magnet = new NextDigitalSensor("magnet");

    double turretCurrentPos;
    private Alliance alliance;

    double previousTime = 0;
    double deltaTime;
    public double tx = 0;
    public double ta = 0;
    public double ty = 0;
    public double newTarget;
    double PIDPower;
    double safePower;
    double offset = 0;
    Angle LLCurrentPos = turretLL.getEncoderPosition();

    private boolean hasTarget = false;

    private final RingoPIDController pid = new RingoPIDController(0.01, 0.001, 0.0005);
    // 0.005 - 0.0 - 0.0

    private final HashMap<Integer, String> obeliskMap = new HashMap<>();

    public TurretLimelightMechanism(Alliance alliance) {
        this.alliance = alliance;
        obeliskMap.put(36, "36");
    }

    public Command initialize() {
        limelight.start();
        return instant(()-> {
            limelight.startReading(0, 100);// RED
//            Telemetry.log("TURRET initialize");
//            Telemetry.update();
        });
    }

    public void RSTtimer(){
        timer.reset();
    }

    @Override
    public void periodic() {
        runtime = timer.seconds();
        deltaTime = runtime - previousTime;
        previousTime = runtime;

        resultLL = limelight.getLatestResult();

        LLCurrentPos = turretLL.getEncoderPosition();
        turretCurrentPos = LLCurrentPos.into(Degrees);

        PIDPower = pid.calculateOutput(getAngle(), deltaTime);
        safePower = Math.max(-1.0, Math.min(1.0, PIDPower));
        turretLL.setThrottle(safePower);

        if (resultLL != null && !resultLL.getFiducialResults().isEmpty()) {
            boolean fresh = resultLL.getStaleness() < 150;

            boolean hasAprilTag =
                    resultLL.getFiducialResults() != null &&
                            !resultLL.getFiducialResults().isEmpty();

            hasTarget = fresh && hasAprilTag;
            if (hasTarget) {
                tx = -resultLL.getFiducialResults()
                        .get(0).getTargetXDegrees();

                ty = resultLL.getFiducialResults()
                        .get(0).getTargetYDegrees();

                ta = resultLL.getFiducialResults()
                        .get(0).getTargetArea();
            }

//            Telemetry.log("PID power: ", safePower);
//            Telemetry.log("Target X: ", tx);
//            Telemetry.log("Target Y: ", ty);
//            Telemetry.log("Target: ", pid.getTarget());
        }

//        Telemetry.log("runtime: ", runtime);
//        Telemetry.update();
    }

    public Command ResetEncoder() {
        return instant(() -> {
            LLCurrentPos = turretLL.getEncoderPosition();
            turretCurrentPos = turretLL.getEncoderPosition().into(Degrees);

            offset = turretCurrentPos * RobotMap.TURRET_GEAR_RATIO;
//            Telemetry.log("ResetEncoder", "Executed");
//            Telemetry.update();
        });
    }

    public void FullResetEncoder() { // runs in init
        infinite(()-> turretLL.setThrottle(-0.2));
        if (magnet.isTriggered()) {
            ResetEncoder();
            instant(()-> turretLL.setThrottle(0));
        }
    }

    public double getAngle() {
        return (turretCurrentPos * RobotMap.TURRET_GEAR_RATIO) - offset;
    }

    public double getDeltaTime() {
        return deltaTime;
    }

    public double getSafePower() {
        return safePower;
    }

    public RingoPIDController getPID() {
        return pid;
    }

//    public void moveToSetDegree(double deg) {
//        pid.setTarget(deg);
//    }

//    public void moveDegrees() {
//        moveToSetDegree(getAngle() + tx);
//    }




    public void turretAim(Pose robotPose, Pose targetPose) {
        Telemetry.log("result null?", resultLL == null);
        Telemetry.log("valid?", resultLL != null && !resultLL.getFiducialResults().isEmpty());
        Telemetry.log("tx", tx);

        if (resultLL != null && !resultLL.getFiducialResults().isEmpty()) {
                pid.setTarget(getAngle() + tx);
                Telemetry.log("LIMELIGHT IS WORKING");
                Telemetry.update();
        }
//        else {
////          Robot position
//            double rx = robotPose.x();
//            double ry = robotPose.y();
//            double rh = robotPose.heading();
//            // Target positio
//            double tx = targetPose.x();
//            double ty = targetPose.y();
//
//            // Difference between target and robot
//            double dx = tx - rx;
//            double dy = ty - ry;
//
//            // Angle towards target in field coordinates
//            double targetAngle = Math.atan2(dy, dx);
//
//            // Angle relative to robot heading
//            double turretAngle = targetAngle - rh;
//
//            // Normalize to [-PI, PI]
//            turretAngle = Math.atan2(
//                    Math.sin(turretAngle),
//                    Math.cos(turretAngle)
//            );
//
//            newTarget = turretAngle;
//            pid.setTarget(Math.toDegrees(newTarget));
//        }
    }
}