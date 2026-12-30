// Android Bluetooth Classic SPP motor controller. Pair with phone and connect to ESP32_Motor.
#include <BluetoothSerial.h>
#define IN1 27
#define IN2 26
#define ENA 14
#define IN3 25
#define IN4 33
#define ENB 32
BluetoothSerial SerialBT;
const int MOTOR_SPEED=200;
const unsigned long TIMEOUT_MS=1500;
unsigned long lastMotion=0;
bool moving=false;
void stopRobot(){digitalWrite(IN1,LOW);digitalWrite(IN2,LOW);digitalWrite(IN3,LOW);digitalWrite(IN4,LOW);moving=false;}
void drive(char c){switch(c){case 'F':case 'f':digitalWrite(IN1,HIGH);digitalWrite(IN2,LOW);digitalWrite(IN3,HIGH);digitalWrite(IN4,LOW);break;case 'B':case 'b':digitalWrite(IN1,LOW);digitalWrite(IN2,HIGH);digitalWrite(IN3,LOW);digitalWrite(IN4,HIGH);break;case 'L':case 'l':digitalWrite(IN1,LOW);digitalWrite(IN2,HIGH);digitalWrite(IN3,HIGH);digitalWrite(IN4,LOW);break;case 'R':case 'r':digitalWrite(IN1,HIGH);digitalWrite(IN2,LOW);digitalWrite(IN3,LOW);digitalWrite(IN4,HIGH);break;case 'S':case 's':case '0':stopRobot();return;default:return;}moving=true;lastMotion=millis();}
void setup(){Serial.begin(115200);pinMode(IN1,OUTPUT);pinMode(IN2,OUTPUT);pinMode(IN3,OUTPUT);pinMode(IN4,OUTPUT);pinMode(ENA,OUTPUT);pinMode(ENB,OUTPUT);analogWrite(ENA,MOTOR_SPEED);analogWrite(ENB,MOTOR_SPEED);stopRobot();SerialBT.begin("ESP32_Motor");Serial.println("Bluetooth motor controller ready: ESP32_Motor");}
void loop(){while(SerialBT.available())drive((char)SerialBT.read());while(Serial.available())drive((char)Serial.read());if(moving&&millis()-lastMotion>TIMEOUT_MS)stopRobot();}
