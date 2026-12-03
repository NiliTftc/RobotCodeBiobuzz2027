package org.firstinspires.ftc.teamcode.Mechanisms;

import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.robot.Mechanism;

public class turretMechanism implements Mechanism {
    NextMotor turret = new NextMotor("0C");

    public Command turretCenterAim(Pose robotPose, Pose targetPose) {
        double rpx = robotPose.x();
        double rpy = robotPose.y();

        double tpx = targetPose.x();
        double tpy = targetPose.y();

        double cpx = targetPose.x();
        double cpy = robotPose.y();


        double distanceRpTp = Math.sqrt(Math.pow((rpx - tpx), 2) + Math.pow((rpy - tpy), 2));
        double distanceCpTp = Math.sqrt(Math.pow((cpx - tpx), 2) + Math.pow((cpy - tpy), 2));
        double error = Math.asin(distanceCpTp / distanceRpTp);


        return null;
    }

}
