Feature: ToDo API

  # Safe to run against an instance that already holds data.

  Background:
    * url karate.properties['baseUrl']

  Scenario: the service is healthy
    Given path 'actuator', 'health'
    When method get
    Then status 200
    And match response.status == 'UP'

  Scenario: create, read, update and delete a todo
    Given path 'api', 'todos'
    And request { title: 'Write tests', description: 'with Karate' }
    When method post
    Then status 201
    And match response == { id: '#number', title: 'Write tests', description: 'with Karate', completed: false, dueDate: null, overdue: false, createdAt: '#string', updatedAt: '#string' }
    And match responseHeaders['Location'][0] contains '/api/todos/' + response.id
    * def created = response

    Given path 'api', 'todos', created.id
    When method get
    Then status 200
    And match response == created

    Given path 'api', 'todos', created.id
    And request { title: 'Write more tests', completed: true }
    When method put
    Then status 200
    And match response contains { id: '#(created.id)', title: 'Write more tests', description: null, completed: true, createdAt: '#(created.createdAt)' }

    Given path 'api', 'todos'
    And param completed = true
    When method get
    Then status 200
    And match response[*].id contains created.id
    And match each response contains { completed: true }

    Given path 'api', 'todos', created.id
    When method delete
    Then status 204

    Given path 'api', 'todos', created.id
    When method get
    Then status 404
    And match response.detail == 'Todo ' + created.id + ' was not found'

  Scenario: a todo needs a title
    Given path 'api', 'todos'
    And request { title: '' }
    When method post
    Then status 400
    And match response.errors.title == '#string'

  Scenario: an unknown todo cannot be updated or deleted
    Given path 'api', 'todos', 999999999
    And request { title: 'nothing' }
    When method put
    Then status 404

    Given path 'api', 'todos', 999999999
    When method delete
    Then status 404
