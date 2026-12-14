// READ-ONLY connectivity lab. Keep PCA9685 and servo power disconnected.
// Arduino ESP32 core 3.x legacy BLE API.
#include <BLEDevice.h>
#include <BLEServer.h>
#include <BLEUtils.h>
#define SERVICE "a3f70001-9451-4f3b-a870-1d055e000001"
#define STATUS "a3f70002-9451-4f3b-a870-1d055e000001"
class ServerCallbacks: public BLEServerCallbacks {
  void onDisconnect(BLEServer* s) override { BLEDevice::startAdvertising(); }
};
void setup(){
  Serial.begin(115200);
  BLEDevice::init("DOSE-ONE-LAB");
  BLEServer* server=BLEDevice::createServer();
  server->setCallbacks(new ServerCallbacks());
  BLEService* service=server->createService(SERVICE);
  BLECharacteristic* status=service->createCharacteristic(STATUS,BLECharacteristic::PROPERTY_READ);
  status->setValue("DOSE-LAB-03");
  service->start();
  BLEAdvertising* adv=BLEDevice::getAdvertising();
  adv->addServiceUUID(SERVICE);
  BLEDevice::startAdvertising();
  Serial.println("READ ONLY BLE LAB READY");
}
void loop(){delay(1000);}
