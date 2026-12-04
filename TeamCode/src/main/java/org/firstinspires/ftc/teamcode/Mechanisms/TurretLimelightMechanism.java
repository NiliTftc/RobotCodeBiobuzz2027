package org.firstinspires.ftc.teamcode.Mechanisms;

import static dev.nextftc.units.Units.Degrees;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Data.Alliance;
import org.firstinspires.ftc.teamcode.Data.RingoPIDController;
import org.firstinspires.ftc.teamcode.Data.RobotMap;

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
    NextMotor turretLL = new NextMotor("3C");
    NextLimelight limelight = new NextLimelight("limelight");
    LLResult resultLL = limelight.getLatestResult();

    NextDigitalSensor magnet = new NextDigitalSensor("magnet");

    double turretCurrentPos;
    private Alliance alliance;

    double previousTime = 0;
    double deltaTime;
    public double tx = 0;
    public double ta = 0;
    public double ty = 0;
    double offset = 0;

    private boolean hasTarget = false;
    private final RingoPIDController pid = new RingoPIDController(0.007, 0.0, 0.00001);
    // 0.005 - 0.0 - 0.0

    private final HashMap<Integer, String> obeliskMap = new HashMap<>();

    public TurretLimelightMechanism(Alliance alliance) {
        this.alliance = alliance;

        obeliskMap.put(33, "33");

    }

    public Command initialize() {
        limelight.start();
        return infinite(()-> limelight.startReading(0, 100));// RED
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

        Angle LLCurrentPos = turretLL.getEncoderPosition();
        turretCurrentPos = LLCurrentPos.into(Degrees);

        double PIDPower = pid.calculateOutput(getAngle(), deltaTime);
        double safePower = Math.max(-1.0, Math.min(1.0, PIDPower));




        Telemetry.log("deltaTime: ", deltaTime);
        Telemetry.log("offset: ", offset);
        Telemetry.log(" limelight status: ", limelight.getLatestResult().isValid());
        Telemetry.log("getAngle: ", getAngle());
        limelight.getLatestResult();


        if (resultLL.isValid()) {
            tx = resultLL.getTx();
            ty = resultLL.getTy();
            ta = resultLL.getTa();

            Telemetry.log("PID power: ", safePower);
            Telemetry.log("Target X: ", tx);
            Telemetry.log("Target Y: ", ty);
            Telemetry.log("Target: ", pid.getTarget());
            Telemetry.update();
        } else {
            hasTarget = false;
            Telemetry.log("Limelight", "No Targets");
            Telemetry.update();
        }
    }

    public void ResetEncoder() {
        offset = (turretCurrentPos * RobotMap.TURRET_GEAR_RATIO);
    }

    public void FullResetEncoder() { // רץ בINIT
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
        if (resultLL.isValid()) {
            pid.setTarget(getAngle() + tx);
        } else {
            double newTarget;
            double rh = robotPose.heading();
            double rx = robotPose.x();
            double ry = robotPose.y();
            double tx = targetPose.x();
            double ty = targetPose.y();
            double cx = Math.abs(tx - rx);
            double cy = Math.abs(ty - ry);

//            double distanceRpTp = Math.sqrt(Math.pow((rpx - tpx), 2) + Math.pow((rpy - tpy), 2));
//            double distanceCpTp = Math.sqrt(Math.pow((cpx - tpx), 2) + Math.pow((cpy - tpy), 2));
            double alpha = Math.atan2(cy, cx);

            if (rx < tx) {
                if (ry < ty){
                    newTarget = rh - alpha;
                }else {
                    newTarget = rh + alpha;
                }
            }else {
                if (ry >= ty){
                    newTarget = 180 - rh + alpha;
                }else {
                    newTarget = 180 - rh - alpha;
                }
            }
            pid.setTarget(newTarget);
        }
    }
}