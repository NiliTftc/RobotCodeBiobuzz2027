package org.firstinspires.ftc.teamcode.Mechanisms;

import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;

import dev.nextftc.hardware.actuators.NextCRServo;
import dev.nextftc.hardware.actuators.NextMotor;
import dev.nextftc.hardware.actuators.NextServo;
import dev.nextftc.robot.Mechanism;

public class IntakeMechanism implements Mechanism {

    NextMotor Intake = new NextMotor("0C");
    NextServo LeftRampServo = new NextServo("00C");
    NextServo RightRampServo = new NextServo("01C");

    public Command initialize() {
          return sequential(
                  instant(()-> Intake.setZeroPowerBehavior(NextMotor.ZeroPowerBehavior.BRAKE)),
                  instant(()-> Intake.setDirection(NextMotor.Direction.REVERSE))
                  );
    }


    public Command IntakePow(double pow) {
        return instant(() -> Intake.setThrottle(pow));
    }

    public Command IntakeStop() {
        return instant(() -> Intake.setThrottle(0.0));
    }

    public Command RampServosMove(double pos) {
        return instant(() -> {
            LeftRampServo.setPosition(1 - pos);
            RightRampServo.setPosition(pos);
        });
    }

    public Command RampIntake(double pos , double pow) {
        return parallel(
                RampServosMove(pos),
                IntakePow(pow)
        );
    }
}
