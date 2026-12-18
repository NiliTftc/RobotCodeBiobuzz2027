package org.firstinspires.ftc.teamcode.pedro;


import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {

//    public static PinpointConfig localizerConfig;

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(-3.931969469926489);
        c.yPodOffset.set(-3.6717740757258857);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    // public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
    //    c.name.set("pinpoint");
    //    c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
    //    c.xPodOffset.set(1.1918506472129522);
    //    c.yPodOffset.set(-1.435067935252753);
    //    c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
    //    c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
    //    c.globalDistanceUnit.set(DistanceUnit.INCH);
    //    c.offsetUnits.set(DistanceUnit.INCH);
    //});

    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("2E");
        c.frontRightName.set("0E");
        c.backLeftName.set("3E");
        c.backRightName.set("1E");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.3);
                Controller secondaryTranslationalForward = Controller.proportional(0.1);
                Controller primaryTranslationalLateral = Controller.proportional(0.3);
                Controller secondaryTranslationalLateral = Controller.proportional(0.1);
                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));
                c.coast.set(Controller.proportionalFeedforward(0.010978350889324107));
                c.brake.set(Controller.proportionalFeedforward(0.008731598255925491));
                c.headingFeedback.set(Controller.proportional(5.258721785960744));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.05642143125655298, 0.0063829525363003695));
                c.linearBrakeCoefficients.set(Matrix.diag(0.10605894992901523, 0.08719146175596092));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0014663966976606565, 0.0013837064502458813));
                c.maxAchievableForwardVelocity.set(72.72923108818539);
                c.maxAchievableStrafeVelocity.set(52.34323936525474);
                c.naturalForwardDeceleration.set(85.01144677379789);
                c.naturalStrafeDeceleration.set(104.49787535782846);
            }
    );


    // public static ForesightConfig foresightConfig = new ForesightConfig(
    //            c -> {
    //                Controller primaryTranslationalForward = Controller.proportional(0.6352969411803843);
    //                Controller secondaryTranslationalForward = Controller.proportional(0.2347252443192424);
    //                Controller primaryTranslationalLateral = Controller.proportional(2.862174025869175);
    //                Controller secondaryTranslationalLateral = Controller.proportional(1.0574968238601608);
    //
    //                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
    //                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));
    //
    //                c.coast.set(Controller.proportionalFeedforward(0.014455036207122034));
    //                c.brake.set(Controller.proportionalFeedforward(0.012286780776053729));
    //
    //                c.headingFeedback.set(Controller.proportional(9.054630003606018));
    //                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.0655819470382487, 0.0087550491744754));
    //
    //                c.linearBrakeCoefficients.set(Matrix.diag(0.13043698982708973, 0.07302224792288167));
    //                c.quadraticBrakeCoefficients.set(Matrix.diag(0.0013388659087775056, 0.002015131341382244));
    //
    //                c.maxAchievableForwardVelocity.set(64.3919971837115);
    //                c.maxAchievableStrafeVelocity.set(43.86625112434454);
    //                c.naturalForwardDeceleration.set(51.51369665876153);
    //                c.naturalStrafeDeceleration.set(96.27044691734152);
    //            }
    //    );

    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)
        );
    }
}