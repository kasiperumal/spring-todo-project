Feature: Request logging filter

  # Verifies the logging filter is registered for all paths, does not alter
  # response content or status codes, and emits a structured log line per request.

  Background:
    * url karate.properties['baseUrl']

  Scenario: health check is unaffected by the logging filter
    Given path 'actuator', 'health'
    When method get
    Then status 200
    And match response.status == 'UP'

  Scenario: successful POST and DELETE are served correctly
    Given path 'api', 'todos'
    And request { title: 'Logging filter smoke test' }
    When method post
    Then status 201
    And match response contains { title: 'Logging filter smoke test', completed: false }
    * def id = response.id

    Given path 'api', 'todos', id
    When method delete
    Then status 204

  Scenario: 4xx error responses pass through the filter unchanged
    Given path 'api', 'todos', 999999999
    When method get
    Then status 404
    And match response.detail contains '999999999'

  Scenario: 400 validation error passes through the filter unchanged
    Given path 'api', 'todos'
    And request { title: '' }
    When method post
    Then status 400
    And match response.errors.title == '#string'

  Scenario: request log line contains method path status and duration
    * def LogCapture = Java.type('com.kasiperumal.todo.LogCapture')
    * def capturing = LogCapture.start()
    # skip when running against an external server (logs are not in-process)
    * if (!capturing) karate.abort()

    Given path 'api', 'todos'
    When method get
    Then status 200

    * def messages = LogCapture.stop()
    * assert messages.length == 1
    * def line = messages[0]
    * match line contains 'GET'
    * match line contains '/api/todos'
    * match line contains '200'
    * match line == '#regex .*\\d+ms.*'
