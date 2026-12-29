#include "InputController.hpp"

#if defined(USE_STM32H747I_DISCO)
#include "stm32h747i_discovery.h"
#define HAS_BSP_INPUT 1
#else
#define HAS_BSP_INPUT 0
#endif

// STM32H747I-DISCO Hardware Mapping (Polling / GPIO Mode, no interrupt):
// Joystick B3 (GPIO_MODE_INPUT, GPIO_PULLUP -> active LOW):
//   SEL   : GPIOK, PIN 2
//   DOWN  : GPIOK, PIN 3
//   LEFT  : GPIOK, PIN 4
//   RIGHT : GPIOK, PIN 5
//   UP    : GPIOK, PIN 6
// Button B2 (GPIO_MODE_INPUT -> active HIGH):
//   B2    : GPIOC, PIN 13
//
// The pins are sampled once per update() call, i.e. once per game loop (>= 16 ms).
// This period is longer than usual contact bounce, so no extra debounce is needed.
// Trade-off: a press shorter than one loop can be missed.

static InputState readPins() {
    InputState s = { false, false, false, false, false, false, false };
#if HAS_BSP_INPUT
    s.up    = (HAL_GPIO_ReadPin(JOY1_UP_GPIO_PORT,    JOY1_UP_PIN)    == GPIO_PIN_RESET);
    s.down  = (HAL_GPIO_ReadPin(JOY1_DOWN_GPIO_PORT,  JOY1_DOWN_PIN)  == GPIO_PIN_RESET);
    s.left  = (HAL_GPIO_ReadPin(JOY1_LEFT_GPIO_PORT,  JOY1_LEFT_PIN)  == GPIO_PIN_RESET);
    s.right = (HAL_GPIO_ReadPin(JOY1_RIGHT_GPIO_PORT, JOY1_RIGHT_PIN) == GPIO_PIN_RESET);
    s.sel   = (HAL_GPIO_ReadPin(JOY1_SEL_GPIO_PORT,   JOY1_SEL_PIN)   == GPIO_PIN_RESET);
    s.b2    = (HAL_GPIO_ReadPin(BUTTON_WAKEUP_GPIO_PORT, BUTTON_WAKEUP_PIN) == GPIO_PIN_SET);
    s.b1    = s.b2;
#endif
    return s;
}

InputController::InputController() {
    currentState = { false, false, false, false, false, false, false };
    previousState = currentState;
    justPressedState = currentState;
}

void InputController::init() {
#if HAS_BSP_INPUT
    // Plain GPIO inputs: the BSP does not enable any EXTI line in this mode
    BSP_JOY_Init(JOY1, JOY_MODE_GPIO, JOY_ALL);
    BSP_PB_Init(BUTTON_WAKEUP, BUTTON_MODE_GPIO);
#endif

    // A button already held at startup does not count as a new press
    currentState = readPins();
    previousState = currentState;
}

void InputController::update() {
    previousState = currentState;
    currentState = readPins();

    // A press is a transition from released to pressed between two samples
    justPressedState.up    = currentState.up    && !previousState.up;
    justPressedState.down  = currentState.down  && !previousState.down;
    justPressedState.left  = currentState.left  && !previousState.left;
    justPressedState.right = currentState.right && !previousState.right;
    justPressedState.sel   = currentState.sel   && !previousState.sel;
    justPressedState.b2    = currentState.b2    && !previousState.b2;
    justPressedState.b1    = currentState.b1    && !previousState.b1;
}
