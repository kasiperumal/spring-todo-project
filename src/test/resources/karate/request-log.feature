Feature: Request logging

  Background:
    * url karate.properties['baseUrl']

  Scenario: GET /api/todos emits a log line with method, path, status and numeric duration
    * def LogCapture = Java.type('com.kasiperumal.todo.LogCapture')
    * LogCapture.clear()
    Given path 'api', 'todos'
    When method get
    Then status 200
    * def lastLine = LogCapture.getLastLine()
    * match lastLine == '#notnull'
    * match lastLine contains 'GET'
    * match lastLine contains '/api/todos'
    * match lastLine contains '200'
    * def hasNumberMs = function(s) { return /\d+ms/.test(s) }
    * assert hasNumberMs(lastLine)
