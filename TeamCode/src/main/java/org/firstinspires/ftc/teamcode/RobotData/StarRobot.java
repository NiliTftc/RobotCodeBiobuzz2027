package org.firstinspires.ftc.teamcode.RobotData;

import dev.nextftc.robot.NextRobot;

import static com.pedropathing.ivy.groups.Groups.parallel;

import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.Mechanisms.ShooterMechanism;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import dev.nextftc.robot.Mechanism;

public class StarRobot implements NextRobot {
    public final ShooterMechanism shooterMechanism = new ShooterMechanism();

    public StarRobot() {}

    public Command init() {
        return parallel(
                shooterMechanism.initialize()
        );
    }

    @NotNull
    @Override
    public Set<Mechanism> getMechanisms() {
        return Set.of(shooterMechanism);
    }

}
