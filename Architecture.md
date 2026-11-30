## 1. UML-диаграмма классов

```plantuml
@startuml
skinparam classAttributeIconSize 0

abstract class Module {
  - id: int
  - name: String
  - efficiency: int
  - state: ModuleState
  - durability: Durability
  - energyConsumption: EnergyConsumption
  - capacity: Capacity
  - energyReserve: int
  + clone(): Module
  + getType(): String
  + activate(): void
  + deactivate(): void
  + takeDamage(amount): void
  + changeEfficiency(delta): void
  + subscribe(observer): void
  + unsubscribe(observer): void
  + notifyObservers(event): void
}

class ResidentialModule
class EnergyModule
class ResearchModule

class CrewCabin
class MedicalCabin
class SolarModule
class ReactorModule
class BiologyLab
class PhysicsLab

Module <|-- ResidentialModule
Module <|-- EnergyModule
Module <|-- ResearchModule

ResidentialModule <|-- CrewCabin
ResidentialModule <|-- MedicalCabin
EnergyModule <|-- SolarModule
EnergyModule <|-- ReactorModule
ResearchModule <|-- BiologyLab
ResearchModule <|-- PhysicsLab

class Durability
class EnergyConsumption
class Capacity
enum ModuleState

Module *-- Durability
Module *-- EnergyConsumption
Module *-- Capacity
Module --> ModuleState


class Station {
  - maxModules: int
  - modules: List<Module>
  - energyReserve: int
  + addModule(module): void
  + removeById(id): void
  + removeByIndex(index): void
  + transferFrom(source): void
  + sortByEfficiency(): void
  + getIterator(): Iterator
  + findById(id): Module
  + getStationSize(): int
}

class StationIterator {
  - modules: List<Module>
  - current: int
  + hasNext(): boolean
  + next(): Module
}

interface Iterable
interface Iterator

Station ..|> Iterable
StationIterator ..|> Iterator
Station "1" o-- "*" Module
Station ..> StationIterator


interface ModuleFactory {
  + createResidentialModule(): ResidentialModule
  + createEnergyModule(): EnergyModule
  + createResearchModule(name): ResearchModule
}

class StandardModuleFactory
class AdvancedModuleFactory

ModuleFactory <|.. StandardModuleFactory
ModuleFactory <|.. AdvancedModuleFactory

StandardModuleFactory ..> CrewCabin
StandardModuleFactory ..> SolarModule
StandardModuleFactory ..> BiologyLab

AdvancedModuleFactory ..> MedicalCabin
AdvancedModuleFactory ..> ReactorModule
AdvancedModuleFactory ..> PhysicsLab


interface IObservable {
  + subscribe(observer): void
  + unsubscribe(observer): void
  + notifyObservers(event): void
}

interface IObserver {
  + onModuleEvent(event): void
}

class ModuleEvent {
  - type: ModuleEventType
  - timestamp: long
  - moduleId: int
  - amount: int
}

enum ModuleEventType {
  ACTIVATED
  DAMAGED
  ENERGY_CONSUMED
  ENERGY_RECEIVED
  DESTROYED
}

IObservable <|.. Module
IObserver <|.. CommandCenter
Module ..> ModuleEvent
ModuleEvent --> ModuleEventType
CommandCenter ..> ModuleEvent


class CommandCenter {
  - station: Station
  - proxy: EnvironmentProxy
  - totalDamage: int
  - destroyedModuleIds: Set<Integer>
  - pendingRemoval: List<Module>
  + add(module): void
  + remove(module): void
  + setEnvironment(environment): void
  + applyEnvironment(tick): void
  + consumeEnergyForTick(): void
  + flushDestroyed(): void
  + printStats(): void
  + interact(object, module): void
  + transferEnergy(source, target, amount): void
  + conductResearch(module, bonus): boolean
  + repairModule(module, amount): boolean
  + onModuleEvent(event): void
}

CommandCenter --> Station
CommandCenter --> EnvironmentProxy
CommandCenter ..> ExternalObject


interface Environment {
  + getName(): String
  + getConsumptionMultiplier(module): double
  + allows(module, action): boolean
  + applyEffect(module, tick): void
}

class EnvironmentProxy {
  - environment: Environment
  + getName(): String
  + getConsumptionMultiplier(module): double
  + allows(module, action): boolean
  + applyEffect(module, tick): void
}

class EarthOrbit
class DeepSpace
class AsteroidField

enum EnvironmentAction {
  APPLY_EFFECT
  RESEARCH
  ENERGY_TRANSFER
  REPAIR
}

Environment <|.. EnvironmentProxy
Environment <|.. EarthOrbit
Environment <|.. DeepSpace
Environment <|.. AsteroidField

EnvironmentProxy o-- Environment
EnvironmentProxy ..> EnvironmentAction


interface InteractionStrategy {
  + apply(module): void
}

class InteractionStrategies {
  + {static} forModule(module, strength): InteractionStrategy
}

class ResidentialStrategy {
  - strength: int
}
class EnergyStrategy {
  - strength: int
}
class ResearchStrategy {
  - strength: int
}

InteractionStrategy <|.. ResidentialStrategy
InteractionStrategy <|.. EnergyStrategy
InteractionStrategy <|.. ResearchStrategy

InteractionStrategies ..> InteractionStrategy
DeepSpace ..> InteractionStrategies
AsteroidField ..> InteractionStrategies
SolarStorm ..> InteractionStrategies


abstract class ExternalObject {
  - strength: int
  + interact(center, module): void
}

class CargoContainer
class MeteorShower
class SolarStorm
class SpaceAnomaly

ExternalObject <|-- CargoContainer
ExternalObject <|-- MeteorShower
ExternalObject <|-- SolarStorm
ExternalObject <|-- SpaceAnomaly

ExternalObject ..> CommandCenter

interface StationMediator {
    + findModule(index): Module
    + activateModule(index): void
    + deactivateModule(index): void
    + moveModule(from, to): void
    + repairModule(index, amount): boolean
    + distributeEnergy(index, percent): boolean
    + transferEnergy(from, to, amount): void
    + conductResearch(index, bonus): boolean
    + buildModule(type, name): Module
    + getModules(): List<Module>
    + getStatus(index): String
}

class DefaultStationMediator {
    - station: Station
    - commandCenter: CommandCenter
    - moduleFactory: ModuleFactory
}

StationMediator <|.. DefaultStationMediator
DefaultStationMediator --> Station
DefaultStationMediator --> CommandCenter
DefaultStationMediator --> ModuleFactory

interface Command {
    + execute(): void
}

interface CommandReceiver {
    + activateModule(index): void
    + deactivateModule(index): void
    + moveModule(from, to): void
    + repairModule(index, amount): boolean
    + distributeEnergy(index, percent): boolean
    + startResearch(index, bonus): boolean
    + buildModule(type, name): Module
    + getStatus(index): String
}

class StationFacade {
    - mediator: StationMediator
}

StationFacade ..|> CommandReceiver
StationFacade --> StationMediator

class ActivateModuleCommand
class DeactivateModuleCommand
class MoveModuleCommand
class RepairModuleCommand
class DistributeEnergyCommand
class StartResearchCommand
class BuildModuleCommand
class StatusCommand

Command <|.. ActivateModuleCommand
Command <|.. DeactivateModuleCommand
Command <|.. MoveModuleCommand
Command <|.. RepairModuleCommand
Command <|.. DistributeEnergyCommand
Command <|.. StartResearchCommand
Command <|.. BuildModuleCommand
Command <|.. StatusCommand

CommandReceiver <.. ActivateModuleCommand
CommandReceiver <.. DeactivateModuleCommand
CommandReceiver <.. MoveModuleCommand
CommandReceiver <.. RepairModuleCommand
CommandReceiver <.. DistributeEnergyCommand
CommandReceiver <.. StartResearchCommand
CommandReceiver <.. BuildModuleCommand
CommandReceiver <.. StatusCommand

abstract class Handler {
    # next: Handler
    + handle(input): Command
    + setNext(next): Handler
}

class ActivateHandler
class DeactivateHandler
class MoveHandler
class RepairHandler
class EnergyHandler
class ResearchHandler
class BuildHandler
class StatusHandler
class HelpHandler

Handler <|-- ActivateHandler
Handler <|-- DeactivateHandler
Handler <|-- MoveHandler
Handler <|-- RepairHandler
Handler <|-- EnergyHandler
Handler <|-- ResearchHandler
Handler <|-- BuildHandler
Handler <|-- StatusHandler
Handler <|-- HelpHandler

Handler --> Handler : next

@enduml

```

## 2. Паттерны

### Абстрактная фабрика (Abstract Factory)

ModuleFactory объявляет методы создания трёх категорий модулей: жилых, энергетических и исследовательских. StandardModuleFactory и AdvancedModuleFactory реализуют эти методы, создавая разные наборы конкретных модулей. Это позволяет создавать семейства объектов без привязки клиентского кода к конкретным классам.

### Итератор (Iterator)

StationIterator обеспечивает последовательный обход модулей станции. Station предоставляет собственный итератор и поддерживает интерфейс Iterable<Module>, благодаря чему модули можно перебирать с помощью цикла for-each.

### Наблюдатель (Observer)

Паттерн Observer используется для оповещения командного центра о событиях, происходящих с модулями. Module реализует интерфейс IObservable, а CommandCenter реализует IObserver. При активации, повреждении, уничтожении и изменении энергетического резерва модуль отправляет соответствующее событие наблюдателям. Предусмотрены подписка и отписка от уведомлений, а также защита от повторной подписки одного наблюдателя.

### Заместитель (Proxy)

EnvironmentProxy реализует интерфейс Environment и выступает посредником между командным центром и конкретным окружением. Перед выполнением разрешённых операций он проверяет доступность действий с помощью метода allows(). После проверки запрос передаётся реальному объекту окружения. Это позволяет ограничивать действия в зависимости от условий среды.

### Стратегия (Strategy)

Паттерн Strategy используется для выбора алгоритма воздействия на разные категории модулей. Интерфейс InteractionStrategy определяет общий метод применения воздействия. Классы ResidentialStrategy, EnergyStrategy и ResearchStrategy реализуют разные варианты поведения. Эти стратегии используются в DeepSpace и SolarStorm, что позволяет изменять алгоритм воздействия в зависимости от типа модуля без изменения общей логики взаимодействия.

### Посредник (Mediator)

Интерфейс StationMediator определяет операции управления станцией. Класс DefaultStationMediator реализует этот интерфейс и координирует взаимодействие объектов Station, CommandCenter и ModuleFactory. Посредник отвечает за поиск модулей по индексу, активацию, деактивацию, перемещение, ремонт, распределение энергии, исследования и строительство модулей.

### Команда (Command)

Интерфейс Command определяет метод execute(). Отдельные классы команд инкапсулируют операции управления станцией: активацию, деактивацию, перемещение, ремонт, распределение энергии, исследование, строительство и получение статуса. Команды обращаются к получателю CommandReceiver, не выполняя операции самостоятельно.

### Фасад (Facade)

Класс StationFacade предоставляет единый интерфейс для взаимодействия с подсистемой станции. Он реализует CommandReceiver и передаёт выполнение операций объекту StationMediator. Благодаря этому обработчикам команд не требуется знать внутреннее устройство станции и командного центра.

### Цепочка обязанностей (Chain of Responsibility)

Абстрактный класс Handler содержит ссылку на следующий обработчик и определяет метод handle(). Конкретные обработчики распознают текстовые команды activate, deactivate, move, repair, energy, research, build, status и help. Если команда не соответствует назначению текущего обработчика, он передаёт её следующему элементу цепочки.
## 3. Результаты сценариев

Команда компиляции:

## 3. Результаты сценариев

Для проверки интеграции компонентов используется класс Test, содержащий пять демонстрационных сценариев.

1. **Строительство и активация модулей.** Проверяется создание солнечной панели и жилого отсека, выполнение команд активации и получение состояния станции.
2. **Ремонт и распределение энергии.** Проверяются повреждение модуля, восстановление прочности и передача энергии из резерва станции модулю.
3. **Перемещение и исследование.** Проверяются перемещение биолаборатории на позицию с индексом 0 и увеличение эффективности в результате исследования.
4. **Взаимодействие через Mediator и Observer.** Проверяются создание реактора и физической лаборатории, передача энергии между ними, получение уведомления о повреждении и вывод статистики командного центра.
5. **Обработка ошибочных команд.** Проверяется реакция на некорректные аргументы, неизвестные команды и неправильное количество параметров.

Последний запуск программы подтвердил успешное выполнение всех пяти сценариев. Проверены основные операции станции, взаимодействие компонентов и обработка ошибочного пользовательского ввода.
## 4. Вывод

В ходе лабораторной работы реализована и интегрирована система управления орбитальной станцией. В проекте применены паттерны Abstract Factory, Iterator, Observer, Proxy, Strategy, Mediator, Command, Facade и Chain of Responsibility.

Реализованы создание и управление модулями, обработка событий, взаимодействие с окружающей средой, координация компонентов станции и обработка пользовательских команд. Проведено тестирование основных сценариев работы системы и обработки некорректного ввода.