# SmartCity System

Aqlli shaharni boshqarish tizimining konsol simulyatsiyasi (Lab Work №1).
Tizim yoritish, transport, xavfsizlik va energiya quyi tizimlarini bitta markaziy
boshqaruv orqali birlashtiradi. Foydalanuvchi roliga qarab ruxsatlar (RBAC) qo'llanadi.

## Ishga tushirish

IntelliJ IDEA: `src/smartcity/Main.java` → **Run**.

Terminal:
```bash
javac -d out/smartcity $(find src/smartcity -name "*.java")
java -cp out/smartcity smartcity.Main
```

Foydalanuvchilar:

| Login | Parol | Rol |
|---|---|---|
| `admin` | `admin123` | ADMIN |
| `operator` | `op123` | OPERATOR |
| *(bo'sh)* | – | GUEST |

## Testlar

IntelliJ IDEA: `test` papkasi → o'ng tugma → **Run 'All Tests'**.

Terminal:
```bash
J=lib/junit-platform-console-standalone-1.11.3.jar
javac -cp $J -d out/smartcity-test $(find src/smartcity test -name "*.java")
java -jar $J execute -cp out/smartcity-test --select-package smartcity
```

## Arxitektura

```
ui  ──►  core  ──►  modules
```

| Qatlam | Vazifasi |
|---|---|
| `ui` | Konsol menyu: kiritishni o'qiydi, natijani ko'rsatadi, xatolarni ushlaydi |
| `core` | Boshqaruv: rejimlar, RBAC, qurilmalarni yaratish, tashqi tizimlarga ulanish |
| `modules` | Shaharning o'zi: chiroqlar, svetoforlar, kameralar, energiya |

Chaqiruvlar faqat yuqoridan pastga boradi. `modules` `core` yoki `ui` haqida hech narsa bilmaydi.

```
ConsoleMenu ──► CityAccessProxy ──► CityController ──► LightingSystem ── District ── Street ── Lamp
  (ui)          (RBAC + jurnal)     (Singleton,         TransportSystem ── TrafficLight
                                      Facade)            SecuritySystem ── Camera
                                                         EnergySystem ── EnergyMeterAdapter ── ThirdPartyPowerMeter
```

## Design patternlar

| # | Pattern | Klass | Yechadigan muammo |
|---|---|---|---|
| 1 | **Singleton** | `core/CityController` (lazy), `core/singleton/EventLog` (eager) | Shaharda bitta markaziy boshqaruv va bitta umumiy jurnal bo'lishi kerak |
| 2 | **Facade** | `core/CityController` | `nightMode()` kabi bitta metod to'rtta quyi tizimni boshqaradi, UI ularni bilmaydi |
| 3 | **Proxy** | `core/proxy/CityAccessProxy` | Har bir amaldan oldin foydalanuvchi rolini tekshiradi (RBAC) va jurnalga yozadi |
| 4 | **Factory Method** | `core/factories/DeviceCreator` → `LampCreator`, `CameraCreator` | Qaysi qurilma yaratilishini subklass hal qiladi, yangi tur qo'shish mavjud kodni o'zgartirmaydi |
| 5 | **Builder** | `core/builders/TrafficLightBuilder` | Ko'p parametrli svetoforni o'qiladigan qadamlar bilan, standart qiymatlar va tekshiruv bilan yaratadi |
| 6 | **Composite** | `modules/lighting/LightingComponent`, `LightingGroup`, `District`, `Street`, `Lamp` | Tuman → ko'cha → chiroq ierarxiyasini bitta chaqiruv bilan boshqarish |
| 7 | **Adapter** | `core/adapters/EnergyMeterAdapter` (target: `modules/energy/EnergyMonitor`) | Tashqi hisoblagich vatt va massiv bilan ishlaydi, shahar esa `List<Device>` va kWh kutadi |

Har bir pattern klassida Javadoc orqali pattern nomi va maqsadi ko'rsatilgan.

## RBAC

| Ruxsat | ADMIN | OPERATOR | GUEST |
|---|:-:|:-:|:-:|
| `VIEW_STATUS`: holat, chiroqlar, svetoforlar | ✅ | ✅ | ✅ |
| `VIEW_ENERGY`: energiya hisoboti | ✅ | ✅ | ✅ |
| `CONTROL_LIGHTING`: tuman, yorqinlik | ✅ | ✅ | ❌ |
| `CONTROL_TRAFFIC`: svetofor rejimi | ✅ | ✅ | ❌ |
| `CHANGE_MODE`: kunduzgi, tungi, tejash | ✅ | ✅ | ❌ |
| `CONTROL_SECURITY`: kameralar | ✅ | ❌ | ❌ |
| `EMERGENCY`: favqulodda rejim, signalizatsiya | ✅ | ❌ | ❌ |
| `VIEW_LOGS`: hodisalar jurnali | ✅ | ❌ | ❌ |

Menyu faqat ruxsat etilgan bandlarni ko'rsatadi. Yashirin band raqami qo'lda kiritilsa ham
Proxy uni rad etadi, chunki asosiy himoya menyuda emas, Proxy'da turadi.

## Shahar rejimlari

| Rejim | Yoritish | Transport | Xavfsizlik | Energiya |
|---|---|---|---|---|
| Kunduzgi | o'chiq | Normal | signal o'chiriladi | normal |
| Tungi | yoqiq, 100% | Sariq miltillash | kameralar faol | normal |
| Tejash | yoqiq, 50% | Normal | – | tejash rejimi |
| Favqulodda | yoqiq, 100% | Hammasi qizil | kameralar + signal | normal |

## Struktura

```
src/smartcity/
├── Main.java
├── core/
│   ├── CityController.java      Singleton + Facade
│   ├── CityOperations.java      controller va proxy interfeysi
│   ├── CityMode.java
│   ├── auth/                    Permission, Role, User, AuthService
│   ├── proxy/                   CityAccessProxy, AccessDeniedException
│   ├── factories/               DeviceCreator, LampCreator, CameraCreator
│   ├── builders/                TrafficLightBuilder
│   ├── adapters/                ThirdPartyPowerMeter, EnergyMeterAdapter
│   └── singleton/               EventLog
├── modules/
│   ├── device/                  Device
│   ├── lighting/                LightingComponent, LightingGroup, District, Street, Lamp, LightingSystem
│   ├── transport/               TrafficLight, TrafficMode, TransportSystem
│   ├── security/                Camera, SecuritySystem
│   └── energy/                  EnergyMonitor, EnergySystem
└── ui/
    └── ConsoleMenu.java

test/smartcity/
├── core/        SingletonTest, FacadeTest
│   ├── proxy/       RbacTest
│   ├── auth/        AuthServiceTest
│   ├── factories/   FactoryMethodTest
│   ├── builders/    BuilderTest
│   └── adapters/    AdapterTest
├── modules/lighting/ CompositeTest
└── ui/          SystemTest (butun tizim konsol orqali)
```
