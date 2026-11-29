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

## 3. Результаты сценариев

Команда компиляции:

```bash
javac -d out $(find src -name "*.java")
java -cp out Test
```
`Test` выполняет четыре сценария этапа 5 (EarthOrbit со статистикой; DeepSpace через прокси; SolarStorm; CargoContainer) и проверки с итоговым счётом: стратегии по категориям, однократный учёт Destroyed и отложенное удаление, прокси в разных окружениях, операции центра, воспроизводимость SpaceAnomaly, независимые обходы и копирование. При сбое проверки программа завершается с кодом 1. Последний прогон: 42 проверки пройдены, 0 провалено.

## 4. Вывод

В ходе лабораторной работы реализованы и интегрированы паттерны Observer, Proxy и Strategy, добавлены новые окружения и внешние объекты. Проверена совместная работа компонентов станции, обработка событий, управление доступом к операциям и взаимодействие модулей. Поставленные задачи лабораторной работы выполнены.
