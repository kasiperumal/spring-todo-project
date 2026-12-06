Feature: Request logging filter transparency

  # Verifies that the request logging filter does not alter HTTP responses
  # for any method, path, or status code.

  Background:
    * url karate.properties['baseUrl']

  Scenario: successful GET is unaffected by the logging filter
    Given path 'api', 'todos'
    When method get
    Then status 200
    And match response == '#[]'

  Scenario: successful POST response is unaffected by the logging filter
    Given path 'api', 'todos'
    And request { title: 'Logging filter test todo' }
    When method post
    Then status 201
    And match response contains { id: '#number', title: 'Logging filter test todo', completed: false }
    * def id = response.id

    Given path 'api', 'todos', id
    When method delete
    Then status 204

  Scenario: 400 error response is unaffected by the logging filter
    Given path 'api', 'todos'
    And request { title: '' }
    When method post
    Then status 400
    And match response.errors.title == '#string'

  Scenario: 404 error response is unaffected by the logging filter
    Given path 'api', 'todos', 999999999
    When method get
    Then status 404
    And match response.detail == '#string'
