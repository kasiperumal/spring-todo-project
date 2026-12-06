Feature: ToDo due dates

  # Safe to run against an instance that already holds data.

  Background:
    * url karate.properties['baseUrl']
    * def past = '2000-01-01'
    * def future = '2999-12-31'
    * def today = Java.type('java.time.LocalDate').now(Java.type('java.time.ZoneOffset').UTC).toString()

  Scenario: a due date is saved and returned
    Given path 'api', 'todos'
    And request { title: 'Renew passport', dueDate: '#(future)' }
    When method post
    Then status 201
    And match response contains { dueDate: '#(future)', overdue: false }
    * def id = response.id

    Given path 'api', 'todos', id
    When method get
    Then status 200
    And match response contains { dueDate: '#(future)', overdue: false }

  Scenario: a todo without a due date is never overdue
    Given path 'api', 'todos'
    And request { title: 'Someday' }
    When method post
    Then status 201
    And match response contains { dueDate: null, overdue: false }

  Scenario: an open todo past its date is overdue until it is completed
    Given path 'api', 'todos'
    And request { title: 'File taxes', dueDate: '#(past)' }
    When method post
    Then status 201
    And match response.overdue == true
    * def id = response.id

    Given path 'api', 'todos', id
    And request { title: 'File taxes', dueDate: '#(past)', completed: true }
    When method put
    Then status 200
    And match response.overdue == false

  Scenario: a todo due today is not overdue
    Given path 'api', 'todos'
    And request { title: 'Call the bank', dueDate: '#(today)' }
    When method post
    Then status 201
    And match response.overdue == false

  Scenario: replacing a todo without a due date clears it
    Given path 'api', 'todos'
    And request { title: 'Book flights', dueDate: '#(future)' }
    When method post
    Then status 201
    * def id = response.id

    Given path 'api', 'todos', id
    And request { title: 'Book flights' }
    When method put
    Then status 200
    And match response contains { dueDate: null, overdue: false }

  Scenario Outline: an invalid due date is rejected and names the field
    Given path 'api', 'todos'
    And request { title: 'Bad date', dueDate: '<value>' }
    When method post
    Then status 400
    And match response.errors.dueDate == '#string'

    Examples:
      | value      |
      | 2027-02-30 |
      | next week  |

  Scenario: the list can be filtered by overdue
    Given path 'api', 'todos'
    And request { title: 'Late', dueDate: '#(past)' }
    When method post
    Then status 201
    * def late = response.id

    Given path 'api', 'todos'
    And request { title: 'Early', dueDate: '#(future)' }
    When method post
    Then status 201
    * def early = response.id

    Given path 'api', 'todos'
    And param overdue = true
    When method get
    Then status 200
    And match response[*].id contains late
    And match response[*].id !contains early
    And match each response contains { overdue: true }

    Given path 'api', 'todos'
    And param overdue = false
    And param completed = false
    When method get
    Then status 200
    And match response[*].id contains early
    And match response[*].id !contains late

  Scenario Outline: a non-boolean overdue param is rejected with 400
    Given path 'api', 'todos'
    And param overdue = '<value>'
    When method get
    Then status 400

    Examples:
      | value  |
      | maybe  |
      | 2      |
