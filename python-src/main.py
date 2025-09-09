import pygame
import random
import os

pygame.init()
pygame.mixer.init()

SCREEN_WIDTH = 800
SCREEN_HEIGHT = 600
SCREEN = pygame.display.set_mode((SCREEN_WIDTH, SCREEN_HEIGHT))
pygame.display.set_caption("贪吃良之吃焖子")
try:
    icon = pygame.image.load(os.path.join('img', 'food.png'))
    pygame.display.set_icon(icon)
except Exception as e:
    print(f"无法加载窗口图标: {e}")

WHITE = (255, 255, 255)
BLACK = (0, 0, 0)
GREEN = (0, 255, 0)
RED = (255, 0, 0)

SNAKE_BLOCK_SIZE = 20
IMAGE_SCALE_FACTOR = 1.5
RENDER_BLOCK_SIZE = int(SNAKE_BLOCK_SIZE * IMAGE_SCALE_FACTOR)
SNAKE_SPEED = 10

FONT = pygame.font.SysFont("simhei", 25)

try:
    HEAD_IMG = pygame.image.load(os.path.join('img', 'head.png')).convert_alpha()
    HEAD_IMG = pygame.transform.scale(HEAD_IMG, (RENDER_BLOCK_SIZE, RENDER_BLOCK_SIZE))
    BODY_IMG = pygame.image.load(os.path.join('img', 'body.png')).convert_alpha()
    BODY_IMG = pygame.transform.scale(BODY_IMG, (RENDER_BLOCK_SIZE, RENDER_BLOCK_SIZE))
    FOOD_IMG = pygame.image.load(os.path.join('img', 'food.png')).convert_alpha()
    FOOD_IMG = pygame.transform.scale(FOOD_IMG, (RENDER_BLOCK_SIZE, RENDER_BLOCK_SIZE))
except pygame.error as e:
    print(f"加载图片错误: {e}")
    HEAD_IMG = pygame.Surface((RENDER_BLOCK_SIZE, RENDER_BLOCK_SIZE)); HEAD_IMG.fill(GREEN)
    BODY_IMG = pygame.Surface((RENDER_BLOCK_SIZE, RENDER_BLOCK_SIZE)); BODY_IMG.fill(GREEN)
    FOOD_IMG = pygame.Surface((RENDER_BLOCK_SIZE, RENDER_BLOCK_SIZE)); FOOD_IMG.fill(RED)

SOUNDS = {
    "start": 'start.wav',
    "eat": 'eat.wav',
    "game_over": 'game_over.wav'
}

AUDIO_DIR = 'audio'

for sound_name, filename in SOUNDS.items():
    try:
        sound_path = os.path.join(AUDIO_DIR, filename)
        if os.path.exists(sound_path):
            SOUNDS[sound_name] = pygame.mixer.Sound(sound_path)
        else:
            SOUNDS[sound_name] = None 
    except pygame.error as e:
        print(f"加载 {filename} 音效错误: {e}")
        SOUNDS[sound_name] = None 

def play_sound(sound_name):
    if SOUNDS[sound_name]:
        SOUNDS[sound_name].play()

def message(msg, color):
    mesg = FONT.render(msg, True, color)
    SCREEN.blit(mesg, [SCREEN_WIDTH / 6, SCREEN_HEIGHT / 3])

def game_loop():
    game_over = False
    game_close = False

    x1 = SCREEN_WIDTH / 2
    y1 = SCREEN_HEIGHT / 2

    x1_change = SNAKE_BLOCK_SIZE 
    y1_change = 0
    direction = "right"

    snake_list = []
    length_of_snake = 1

    food_x = round(random.randrange(0, SCREEN_WIDTH - SNAKE_BLOCK_SIZE) / 20.0) * 20.0
    food_y = round(random.randrange(0, SCREEN_HEIGHT - SNAKE_BLOCK_SIZE) / 20.0) * 20.0

    clock = pygame.time.Clock()

    play_sound("start")

    while not game_over:

        while game_close == True:
            score = (length_of_snake - 1) * 10
            SCREEN.fill(BLACK)
            message(f"体重 {score} 斤打开  按C重新开始  按Q关闭", WHITE)
            pygame.display.update()

            for event in pygame.event.get():
                if event.type == pygame.KEYDOWN:
                    if event.key == pygame.K_q:
                        game_over = True
                        game_close = False
                    if event.key == pygame.K_c:
                        game_loop()

        for event in pygame.event.get():
            if event.type == pygame.QUIT:
                game_over = True
            if event.type == pygame.KEYDOWN:
                if event.key == pygame.K_LEFT and x1_change != SNAKE_BLOCK_SIZE:
                    x1_change = -SNAKE_BLOCK_SIZE
                    y1_change = 0
                    direction = "left"
                elif event.key == pygame.K_RIGHT and x1_change != -SNAKE_BLOCK_SIZE:
                    x1_change = SNAKE_BLOCK_SIZE
                    y1_change = 0
                    direction = "right"
                elif event.key == pygame.K_UP and y1_change != SNAKE_BLOCK_SIZE:
                    y1_change = -SNAKE_BLOCK_SIZE
                    x1_change = 0
                    direction = "up"
                elif event.key == pygame.K_DOWN and y1_change != -SNAKE_BLOCK_SIZE:
                    y1_change = SNAKE_BLOCK_SIZE
                    x1_change = 0
                    direction = "down"

        if x1 >= SCREEN_WIDTH or x1 < 0 or y1 >= SCREEN_HEIGHT or y1 < 0:
            play_sound("game_over")
            game_close = True

        x1 += x1_change
        y1 += y1_change
        SCREEN.fill(BLACK)
        offset_x = (RENDER_BLOCK_SIZE - SNAKE_BLOCK_SIZE) / 2
        offset_y = (RENDER_BLOCK_SIZE - SNAKE_BLOCK_SIZE) / 2

        SCREEN.blit(FOOD_IMG, (food_x - offset_x, food_y - offset_y))
        
        snake_head = []
        snake_head.append(x1)
        snake_head.append(y1)
        snake_list.append(snake_head)
        if len(snake_list) > length_of_snake:
            del snake_list[0]

        for x in snake_list[:-1]:
            if x == snake_head:
                play_sound("game_over")
                game_close = True

        for i, block in enumerate(snake_list):
            if i == len(snake_list) - 1:
                # 根据蛇头方向翻转图片
                head_img_to_blit = HEAD_IMG
                if direction == "left":
                    head_img_to_blit = pygame.transform.flip(HEAD_IMG, True, False)
                elif direction == "right":
                    head_img_to_blit = pygame.transform.flip(HEAD_IMG, False, False) # 恢复默认朝向，因为head默认向右
                elif direction == "up":
                    head_img_to_blit = pygame.transform.rotate(HEAD_IMG, 90) # 假设HEAD_IMG默认朝右，向上旋转90度
                elif direction == "down":
                    head_img_to_blit = pygame.transform.rotate(HEAD_IMG, -90) # 向下旋转-90度

                SCREEN.blit(head_img_to_blit, (block[0] - offset_x, block[1] - offset_y))
            else:
                SCREEN.blit(BODY_IMG, (block[0] - offset_x, block[1] - offset_y))

        score = (length_of_snake - 1) * 10
        score_text = FONT.render(f"体重: {score} 斤", True, WHITE)
        SCREEN.blit(score_text, (5, 5))

        pygame.display.update()

        if x1 == food_x and y1 == food_y:
            play_sound("eat")
            length_of_snake += 1
            while True:
                food_x = round(random.randrange(0, SCREEN_WIDTH - SNAKE_BLOCK_SIZE) / 20.0) * 20.0
                food_y = round(random.randrange(0, SCREEN_HEIGHT - SNAKE_BLOCK_SIZE) / 20.0) * 20.0
                if not any(block[0] == food_x and block[1] == food_y for block in snake_list):
                    break

        clock.tick(SNAKE_SPEED)

    pygame.quit()
    quit()

game_loop()