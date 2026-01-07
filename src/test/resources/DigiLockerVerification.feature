Feature: DigiLocker Customer Verification

  Scenario: Verify customer successfully using DigiLocker
    Given DigiLocker init API is called
    When Customer completes DigiLocker verification
    Then Verification should be completed successfully
