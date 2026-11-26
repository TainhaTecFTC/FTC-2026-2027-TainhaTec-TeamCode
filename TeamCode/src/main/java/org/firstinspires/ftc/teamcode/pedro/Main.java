package org.firstinspires.ftc.teamcode.pedro;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name = "main")
public class Main extends OpMode {
    double velocity = 500;
    double tolerance = 100;
    // Motors
    private DcMotor motorIntake;
    private DcMotorEx motorShooter;
    //private DcMotor motorFlower;
    private DcMotor motorConveyor;
    private DcMotor motorIndex;

    private DcMotor frontLeftMotor;
    private DcMotor backLeftMotor;
    private DcMotor frontRightMotor;
    private DcMotor backRightMotor;

    // Shooter Controls
    private double shooterPower = 1;
    private boolean dpadRightLastState = false;
    private boolean dpadLeftLastState = false;

    // Constants
    private static final double POWER_FLOWER = 0.2;
    private static final double SHOOTER_STEP = 0.2;

    @Override
    public void init() {
        // Initialize Intake
        motorIntake = hardwareMap.get(DcMotorEx.class, "motorIntake");
        motorIntake.setDirection(DcMotorSimple.Direction.FORWARD);
        motorIntake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorIntake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Initialize Indexador
        motorIndex = hardwareMap.get(DcMotor.class, "motorConveyor");
        motorIndex.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // Initialize Conveyor
        motorConveyor = hardwareMap.get(DcMotor.class, "motorIndex");
        motorConveyor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        // Initialize Shooter
        motorShooter = hardwareMap.get(DcMotorEx.class, "motorShooter");
        motorShooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorShooter.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        int currentTicks= motorShooter.getCurrentPosition();
        double TicksporRev= 28;
        double Revelutions= currentTicks/TicksporRev;


        // Initialize Flower
        //motorFlower = hardwareMap.get(DcMotor.class, "motorFlower");

        // Initialize Drivetrain Motors (Assign to class fields, avoiding local variable shadowing)
        frontLeftMotor = hardwareMap.get(DcMotor.class, "lf");
        backLeftMotor = hardwareMap.get(DcMotor.class, "lr");
        frontRightMotor = hardwareMap.get(DcMotor.class, "rf");
        backRightMotor = hardwareMap.get(DcMotor.class, "rr");

        frontLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
    }

    @Override

    public void loop() {
        // ======= INTAKE + CONVEYOR =======
        if (gamepad1.dpad_down) {
            motorIntake.setPower(-1.0);
            motorConveyor.setPower(-1.0);
            motorIndex.setPower(1.0);

        } else if (gamepad1.dpad_up) {
            motorIntake.setPower(1.0);
            motorConveyor.setPower(-1.0);
            motorIndex.setPower(-1.0);
        } else {
            motorIntake.setPower(0);
            motorConveyor.setPower(0);
            motorIndex.setPower(0);

        }

        // ======= FLOWER =======
        // if (gamepad1.right_stick_button) {
        //motorFlower.setPower(POWER_FLOWER);
        //} else {
        //motorFlower.setPower(0);
        // }

        // ======= SHOOTER POWER ADJUSTMENT =======
        if (gamepad1.dpad_right && !dpadRightLastState) {
            shooterPower += SHOOTER_STEP;
        }
        if (gamepad1.dpad_left && !dpadLeftLastState) {
            shooterPower -= SHOOTER_STEP;
        }

        dpadRightLastState = gamepad1.dpad_right;
        dpadLeftLastState = gamepad1.dpad_left;

        if (gamepad1.right_trigger_pressed ) {
            motorShooter.setVelocity(velocity);
            if(Math.abs(velocity-motorShooter.getVelocity()) <tolerance) {
                motorIndex.setPower(-1.0);
                motorConveyor.setPower(1.0);
            }

        } else {
            motorShooter.setPower(0);
        }

        // ======= MECANUM DRIVE =======
        double y = -gamepad1.left_stick_y;        // Push forward -> positive y
        double x = gamepad1.left_stick_x * 1.1;   // Strafe right -> positive x
        double rx = gamepad1.right_stick_x;       // Turn right -> positive rx

        double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
        double frontLeftPower = (y + x + rx) / denominator;
        double backLeftPower = (y - x + rx) / denominator;
        double frontRightPower = (y - x - rx) / denominator;
        double backRightPower = (y + x - rx) / denominator;

        frontLeftMotor.setPower(frontLeftPower);
        backLeftMotor.setPower(backLeftPower);
        frontRightMotor.setPower(frontRightPower);
        backRightMotor.setPower(backRightPower);

        // ======= TELEMETRY =======
        telemetry.addData("Shooter Target Power", "%.2f", shooterPower);
        telemetry.addData("Shooter Motor Power", "%.2f", motorShooter.getPower());
    }
}