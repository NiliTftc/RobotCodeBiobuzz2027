package org.firstinspires.ftc.teamcode.Mechanisms;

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
    double offset = 0;
    Angle LLCurrentPos = turretLL.getEncoderPosition();

    private boolean hasTarget = false;

    private final RingoPIDController pid = new RingoPIDController(0.01, 0.0, 0.00001);
    // 0.005 - 0.0 - 0.0

    private final HashMap<Integer, String> obeliskMap = new HashMap<>();

    public TurretLimelightMechanism(Alliance alliance) {
        this.alliance = alliance;
        obeliskMap.put(33, "33");
    }

    public Command initialize() {
        limelight.start();
        return infinite(()-> {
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

        double PIDPower = pid.calculateOutput(getAngle(), deltaTime);
        double safePower = Math.max(-1.0, Math.min(1.0, PIDPower));
        turretLL.setThrottle(safePower);

        if (resultLL == null) {
            hasTarget = false;
//            Telemetry.log("Limelight", "No result available");
            return;
        } else if (resultLL.isValid()) {
            tx = resultLL.getTx();
            ty = resultLL.getTy();
            ta = resultLL.getTa();

//            Telemetry.log("PID power: ", safePower);
//            Telemetry.log("Target X: ", tx);
//            Telemetry.log("Target Y: ", ty);
//            Telemetry.log("Target: ", pid.getTarget());
        } else {
            hasTarget = false;
//            Telemetry.log("Limelight", "No Targets");
        }

//        Telemetry.log("Encoder: ", getAngle());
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

//    public void moveToSetDegree(double deg) {
//        pid.setTarget(deg);
//    }

//    public void moveDegrees() {
//        moveToSetDegree(getAngle() + tx);
//    }


    public void turretAim(Pose robotPose, Pose targetPose) {

        // Robot position
        double rx = robotPose.x();
        double ry = robotPose.y();
        double rh = robotPose.heading();

        // Target position
        double tx = targetPose.x();
        double ty = targetPose.y();

        // Difference between target and robot
        double dx = tx - rx;
        double dy = ty - ry;

        // Angle towards target in field coordinates
        double targetAngle = Math.atan2(dy, dx);

        // Angle relative to robot heading
        double turretAngle = targetAngle - rh;

        // Normalize to [-PI, PI]
        turretAngle = Math.atan2(
                Math.sin(turretAngle),
                Math.cos(turretAngle)
        );

        newTarget = turretAngle;

        pid.setTarget(Math.toDegrees(newTarget));
    }

//    public void turretAim(Pose robotPose, Pose targetPose) {
////        if (resultLL != null && resultLL.isValid()) {
////            pid.setTarget(getAngle() + tx);
////        } else {
//        double rh = robotPose.heading();
//        double rx = robotPose.x();
//        double ry = robotPose.y();
//        double tx = targetPose.x();
//        double ty = targetPose.y();
//        double cx = Math.abs(tx - rx);
//        double cy = Math.abs(ty - ry);
//        double alpha = Math.atan2(cy, cx);
//
//        if (rx < tx) {
//            if (ry < ty) {
//                newTarget = rh - alpha;
//            } else {
//                newTarget = rh + alpha;
//            }
//        } else {
//            if (ry >= ty) {
//                newTarget = 180 - rh + alpha;
//            } else {
//                newTarget = 180 - rh - alpha;
//            }
//        }
//
//        pid.setTarget(newTarget);
////    }
//    }


    public Command FollowPoint(Pose robotPose, Pose targetPose) {
        // Robot pose in field coordinates

        final double rx = robotPose.x();
        final double ry = robotPose.y();
        double heading = robotPose.heading(); // Pedro heading is radians


        // Vector from robot to target in field coordinates
        final double dx = targetPose.x() - rx;
        final double dy = targetPose.y() - ry;

        // World angle from robot to target
        final double alpha = Math.atan2(dy, dx); // [-pi, pi]
        double gamma = heading - alpha;

        // Wrap to [-pi, pi]
        gamma = Math.atan2(Math.sin(gamma), Math.cos(gamma));

        // Convert to degrees
        double gammaDeg = Math.toDegrees(gamma);

        // Clamp to turret mechanical limits
//        gammaDeg = Math.max(RobotMap.MIN_TURRET_ANGLE, Math.min(RobotMap.MAX_TURRET_ANGLE, gammaDeg));

        double finalGammaDeg = gammaDeg;

        return instant(() -> pid.setTarget(finalGammaDeg));

    }
}