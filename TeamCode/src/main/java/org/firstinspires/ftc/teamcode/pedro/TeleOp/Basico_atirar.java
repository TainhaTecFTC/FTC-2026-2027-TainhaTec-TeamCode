package org.firstinspires.ftc.teamcode.pedro.TeleOp;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

@Autonomous(name = "Auto Shooter Conveyor", group = "Autonomous")
public class Basico_atirar extends LinearOpMode {

    private DcMotor motorShooter;
    private DcMotor motorConveyor;

    @Override
    public void runOpMode() {

        motorShooter = hardwareMap.get(DcMotor.class, "motorShooter");
        motorConveyor = hardwareMap.get(DcMotor.class, "motorConveyor");

        telemetry.addData("Status", "Aguardando início");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {

            motorShooter.setPower(-1.0);
            motorConveyor.setPower(-1.0);

            while (opModeIsActive()) {
                telemetry.addData("Shooter", "Ligado");
                telemetry.addData("Conveyor", "Ligado");
                telemetry.update();
            }
        }

        motorShooter.setPower(0);
        motorConveyor.setPower(0);
    }
}