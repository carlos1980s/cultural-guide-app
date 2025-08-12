#!/usr/bin/env python3
"""
Simple script to create basic launcher icons for Android app
"""
from PIL import Image, ImageDraw
import os

def create_icon(size, filename):
    """Create a simple green circular icon"""
    # Create image with transparent background
    img = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Draw green circle
    margin = size // 10
    draw.ellipse([margin, margin, size-margin, size-margin], 
                fill=(46, 125, 50, 255))  # Green color
    
    # Draw white circle inside
    inner_margin = size // 4
    draw.ellipse([inner_margin, inner_margin, size-inner_margin, size-inner_margin], 
                fill=(255, 255, 255, 255))  # White circle
                
    # Draw small green dot in center
    center_margin = size // 2.5
    draw.ellipse([center_margin, center_margin, size-center_margin, size-center_margin], 
                fill=(46, 125, 50, 255))  # Green dot
    
    img.save(filename, 'PNG')
    print(f"Created icon: {filename}")

# Create directory structure
base_path = "CulturalGuideApp/app/src/main/res"
icon_sizes = [
    ("mipmap-mdpi", 48),
    ("mipmap-hdpi", 72),
    ("mipmap-xhdpi", 96),
    ("mipmap-xxhdpi", 144),
    ("mipmap-xxxhdpi", 192)
]

try:
    from PIL import Image, ImageDraw
    
    for folder, size in icon_sizes:
        folder_path = os.path.join(base_path, folder)
        os.makedirs(folder_path, exist_ok=True)
        
        # Create regular and round icons
        create_icon(size, os.path.join(folder_path, "ic_launcher.png"))
        create_icon(size, os.path.join(folder_path, "ic_launcher_round.png"))
    
    print("All icons created successfully!")
    
except ImportError:
    print("PIL (Pillow) not available. Creating placeholder files...")
    
    # Create empty PNG files as placeholders
    for folder, size in icon_sizes:
        folder_path = os.path.join(base_path, folder)
        os.makedirs(folder_path, exist_ok=True)
        
        # Create empty files
        open(os.path.join(folder_path, "ic_launcher.png"), 'a').close()
        open(os.path.join(folder_path, "ic_launcher_round.png"), 'a').close()
    
    print("Placeholder icon files created. You can replace these with proper icons later.")