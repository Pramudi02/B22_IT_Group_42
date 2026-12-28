# Guide for members

## 1. Start

Do the setup in the [README](../README.md) and run the smoke checks. All 4 should pass before you write anything.

## 2. Your branch

| Member | Branch |
|---|---|
| M1 | `224169D-m1-category` |
| M2 | `224073D-m2-plant` |
| M3 | `225090J-m3-sales` |
| M4 | `224187F-m4-client` |
| M5 | `224176V-m5-users` |
| M6 | `224220D-m6-catalog` |

```
git checkout main
git pull
git checkout -b 224169D-m1-category
```

## 3. Your files

Work only in your own folder. `common`, `jenkins`, `pom.xml` and the README are shared, so tell the group before changing them.

```
m1category/
  features/   category-api.feature, category-ui.feature
  steps/      CategoryApiSteps.java, CategoryUiSteps.java
  pages/      one class per page
  api/        one class per group of endpoints
```

## 4. Writing a test

1. Take one test case from our test case document and write it as one scenario. Tag it with its ID.
2. Put the precondition in `Given`, the action in `When` and the expected result in `Then`.
3. Write the missing steps in your `steps` classes. They call your page or API class and do the assertion.

```gherkin
@m1 @api
Feature: ...

  @G42-M1-API-01
  Scenario: ...
    Given the API is used with an admin token
    When ...
    Then the status code is 201
```

Look in `common/steps/CommonSteps.java` first. Login, test plants, status code and response checks are already there.

### Test data

Create what the test needs in `Given`. Write the plain name in the feature file:

```gherkin
Given these plants exist:
  | name    | price | stock |
  | m1 Fern | 5.00  | 10    |
```

The real name gets an id, for example `m1a1b2c Fern`, so tests do not clash. In your steps use `data.plantName("m1 Fern")` for that name and `data.plantId("m1 Fern")` for its id. For categories use `data.categoryName(...)`. Use these names also for what the test itself creates, then everything is deleted after the scenario.

Write plant names with up to 15 characters, because the id adds 5. Category names are cut to their first 5 characters plus the id, so in one scenario those 5 must differ.

Users cannot be deleted, so a test that registers a new user needs a new username in every run.

### Rules

- Expected results come from the SRS or Swagger, not from what the app returns.
- Assertions go in steps, not in page or API classes.
- Keep locators private in the page class.
- For values that change on the page use `Check.eventually`. No `Thread.sleep`.
- No passwords or URLs in the code.
- Name your page or area in your step texts ("the category list shows ..."). Two steps with the same text break the whole run.
- For a bug from our report, add `@bug` and the bug ID. Leave the test failing.

## 5. Commit and push

Commit each small part when it works, with a short message:

```
git add src/test/java/com/group42/m1category
git commit -m "add category page"
git push -u origin 224169D-m1-category
```

Then check the build of your branch in Jenkins. How to start it is in the [README](../README.md#jenkins).

## 6. Before the pull request

1. `git pull origin main`
2. Run your own tests and the smoke checks.
3. Open the pull request and ask another member to review it.
4. Do not delete your branch after the merge.

Check that the page classes have no assertions, nothing is hard-coded, and only your folder is changed.
