# Earthquake Watcher System

`This project was implemented without the use of any AI tools.`

A Java simulation that processes earthquake and watcher events from input files in chronological order, tracking which watchers are close to recent earthquakes.

## How It Works

Two input files are parsed simultaneously:
- **earthquake-file** — XML-like records with id, time, place, coordinates, and magnitude
- **watcher-file** — add/delete/query commands with timestamps

Events from both files are merged into queues and processed in time order. The earthquake list only keeps quakes from the **last 6 hours**; older ones are automatically removed.

A watcher is considered close to an earthquake if:

```
distance(watcher, earthquake) < 2 × magnitude³
```

### Watcher Commands

| Command | Description |
|---------|-------------|
| `add` | Adds a new watcher with name, latitude, longitude |
| `delete` | Removes a watcher by name |
| `query-largest` | Prints the highest-magnitude earthquake in the last 6 hours |

## Data Structures Used

- **DoublyLinkedList** — stores active watchers and recent earthquakes (with custom index-based `get` and `remove`)
- **LinkedQueue** — temporarily buffers events from both files before processing

> `DoublyLinkedList`, `LinkedQueue`, `SinglyLinkedList`, `Queue`, `List`, `ArrayList` base implementations are from *Data Structures and Algorithms in Java* (Goodrich, Tamassia, Goldwasser).

## File Structure

| File | Description |
|------|-------------|
| `Driver.java` | Main class — reads files, merges event queues, drives simulation |
| `Earthquake.java` | Data class for earthquake records |
| `Watcher.java` | Data class for watcher records |
| `DoublyLinkedList.java` | DLL with added index-based get/remove |
| `LinkedQueue.java` | Queue backed by singly linked list |

## Running

Rename your input files to match the hardcoded names in `Driver.java` (`2-earthquake-file`, `2-watcher-file`), then:

```
javac data_assignment2/*.java
java data_assignment2.Driver
```

## Sample Output

```
Gale is added to the watcher-list

No record on list

Earthquake 12km East of Nagoya is inserted into the earthquake-list

Mary is added to the watcher-list

Keith is added to the watcher-list

Earthquake 13km East of Nagoya is inserted into the earthquake-list
Earthquake 13km East of Nagoya is close to Mary
Earthquake 13km East of Nagoya is close to Keith

Henry is added to the watcher-list

Keith is removed from the watcher-list

Largest earthquake in the past 6 hours:
Magnitude 3.717142548579 at 12km East of Nagoya

Yang is added to the watcher-list

Earthquake 13km East of Nagoya is inserted into the earthquake-list
Earthquake 13km East of Nagoya is close to Mary
Earthquake 13km East of Nagoya is close to Henry
Earthquake 13km East of Nagoya is close to Yang

Largest earthquake in the past 6 hours:
Magnitude 2.784859746569 at 13km East of Nagoya
```
